package com.karetskikh.chessmentor.lessons

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Optional on-device TTS. Availability depends on installed voice data. */
class LessonSpeech(context:Context) {
    @Volatile private var ready=false
    @Volatile private var closed=false
    private var engine:TextToSpeech?=null
    init {
        engine=TextToSpeech(context.applicationContext) { status ->
            if(!closed && status==TextToSpeech.SUCCESS) {
                val result=engine?.setLanguage(Locale("ru","RU"))
                ready=result!=null && result>=TextToSpeech.LANG_AVAILABLE
            }
        }
    }
    fun speak(text:String):Boolean {
        val tts=engine ?: return false
        if(!ready || closed)return false
        return tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"lesson_explanation")!=TextToSpeech.ERROR
    }
    fun close() {
        closed=true
        engine?.stop()
        engine?.shutdown()
        engine=null
    }
}
