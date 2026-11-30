package com.karetskikh.chessmentor.lessons

import android.content.Context

/** Local alpha progress store. Room migration remains planned. */
class LessonProgress(context:Context) {
    private val preferences=context.applicationContext.getSharedPreferences("lesson_progress_v1",Context.MODE_PRIVATE)
    fun completed(id:String):Boolean=preferences.getBoolean("completed_$id",false)
    fun bestMistakes(id:String):Int? {
        val key="best_mistakes_$id"
        return if(preferences.contains(key))preferences.getInt(key,0) else null
    }
    fun record(id:String,mistakes:Int) {
        require(mistakes>=0)
        val old=bestMistakes(id)
        preferences.edit()
            .putBoolean("completed_$id",true)
            .putInt("best_mistakes_$id",if(old==null)mistakes else minOf(old,mistakes))
            .apply()
    }
    fun completedCount():Int=OpeningLessons.all.count{completed(it.id)}
}
