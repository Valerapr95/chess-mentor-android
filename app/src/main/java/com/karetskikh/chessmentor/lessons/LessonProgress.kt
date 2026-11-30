package com.karetskikh.chessmentor.lessons

import android.content.Context

/** Local alpha progress store. Room migration remains planned. */
data class LessonError(val lessonId:String,val stepIndex:Int,val attemptedUci:String,val expectedUci:String)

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
    fun recordError(lessonId:String,stepIndex:Int,attemptedUci:String) {
        require(lessonId in OpeningLessons.all.map{it.id})
        require(stepIndex in 0..127)
        require(Regex("[a-h][1-8][a-h][1-8][qrbn]?").matches(attemptedUci))
        val key="errors_$lessonId"
        val entries=preferences.getStringSet(key,emptySet()).orEmpty().toMutableSet()
        entries.add("$stepIndex:$attemptedUci")
        preferences.edit().putStringSet(key,entries).apply()
    }
    fun errors(lessonId:String):List<LessonError> =
        preferences.getStringSet("errors_$lessonId",emptySet()).orEmpty().mapNotNull {
            val parts=it.split(':')
            if(parts.size!=2)return@mapNotNull null
            val index=parts[0].toIntOrNull()?:return@mapNotNull null
            val expected=OpeningLessons.byId(lessonId)?.steps?.getOrNull(index)?.uci?:return@mapNotNull null
            LessonError(lessonId,index,parts[1],expected)
        }.sortedWith(compareBy({it.stepIndex},{it.attemptedUci}))
    fun allErrors():List<LessonError> = OpeningLessons.all.flatMap{errors(it.id)}
    fun clearError(error:LessonError) {
        val key="errors_${error.lessonId}"
        val entries=preferences.getStringSet(key,emptySet()).orEmpty().toMutableSet()
        entries.remove("${error.stepIndex}:${error.attemptedUci}")
        preferences.edit().putStringSet(key,entries).apply()
    }
    fun completedCount():Int=OpeningLessons.all.count{completed(it.id)}
}
