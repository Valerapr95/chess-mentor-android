package com.karetskikh.chessmentor.engine

import android.content.Context
import java.io.File

/**
 * Runs a verified Stockfish executable from Android's native library directory.
 * The executable must be packaged as jniLibs/<abi>/libstockfish.so.
 * No binary is included until its provenance and GPL obligations are verified.
 */
object AndroidStockfish {
    fun executable(context:Context):File? {
        val file=File(context.applicationInfo.nativeLibraryDir,"libstockfish.so")
        return file.takeIf { it.isFile && it.canExecute() }
    }

    fun available(context:Context):Boolean=executable(context)!=null

    fun start(context:Context):UciSession {
        val binary=executable(context)
            ?:throw IllegalStateException("Stockfish не установлен в этой сборке")
        val process=ProcessBuilder(binary.absolutePath)
            .redirectErrorStream(true)
            .start()
        return UciSession(process)
    }
}
