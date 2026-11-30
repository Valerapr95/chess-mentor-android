package com.karetskikh.chessmentor.engine

import com.karetskikh.chessmentor.core.ChessGame
import com.karetskikh.chessmentor.core.ChessMove
import java.io.BufferedReader
import java.io.Closeable
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * UCI process transport. Must be called from a worker thread, never from Compose/main.
 * Requires an audited, executable Android-compatible engine supplied separately.
 */
class UciSession(private val process: Process) : Closeable {
    private val closed=AtomicBoolean(false)
    private val messages=LinkedBlockingQueue<String>()
    private val writer=OutputStreamWriter(process.outputStream, Charsets.UTF_8).buffered()
    private val readerThread=Thread {
        try {
            BufferedReader(InputStreamReader(process.inputStream,Charsets.UTF_8)).use { input ->
                while(true) {
                    val line=input.readLine() ?: break
                    messages.offer(line)
                }
            }
        } catch (_:Exception) {
            // Process may be destroyed during cancellation.
        } finally {
            messages.offer("__uci_eof__")
        }
    }.apply { isDaemon=true;name="chess-uci-reader";start() }

    @Synchronized private fun send(command:String) {
        check(!closed.get()){"Engine is closed"}
        writer.write(command)
        writer.newLine()
        writer.flush()
    }

    private fun awaitLine(timeoutMs:Long,accept:(String)->Boolean):String {
        val deadline=System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(timeoutMs)
        while(true) {
            val remaining=deadline-System.nanoTime()
            if(remaining<=0L)throw IllegalStateException("Engine response timed out")
            val line=messages.poll(remaining,TimeUnit.NANOSECONDS)
                ?:throw IllegalStateException("Engine response timed out")
            if(line=="__uci_eof__")throw IllegalStateException("Engine process exited")
            if(accept(line))return line
        }
    }

    fun initialize(timeoutMs:Long=5000L) {
        require(timeoutMs>0)
        send("uci")
        awaitLine(timeoutMs){it.trim()=="uciok"}
        send("isready")
        awaitLine(timeoutMs){it.trim()=="readyok"}
    }

    /** Blocking search. Caller owns threading and cancellation. */
    fun bestMove(game:ChessGame,moveTimeMs:Int=1000,timeoutMs:Long=5000L):ChessMove? {
        require(timeoutMs>moveTimeMs.toLong())
        messages.clear()
        for(command in UciProtocol.searchCommands(game,moveTimeMs))send(command)
        val response=awaitLine(timeoutMs){it.startsWith("bestmove ")}
        return UciProtocol.parseBestMove(response,game)
    }

    fun stop() {
        if(!closed.get())runCatching{send("stop")}
    }

    fun configure(level:UciProtocol.Difficulty,timeoutMs:Long=5000L) {
        require(timeoutMs>0)
        for(command in UciProtocol.difficultyCommands(level))send(command)
        send("isready")
        awaitLine(timeoutMs){it.trim()=="readyok"}
    }

    fun bestMove(game:ChessGame,level:UciProtocol.Difficulty):ChessMove? =
        bestMove(game,level.moveTimeMs,level.moveTimeMs.toLong()+5000L)

    fun newGame(timeoutMs:Long=5000L) {
        require(timeoutMs>0)
        messages.clear()
        send("ucinewgame")
        send("isready")
        awaitLine(timeoutMs){it.trim()=="readyok"}
    }

    override fun close() {
        if(closed.compareAndSet(false,true)) {
            runCatching{writer.write("quit\n");writer.flush()}
            runCatching{writer.close()}
            process.destroy()
            readerThread.interrupt()
        }
    }
}
