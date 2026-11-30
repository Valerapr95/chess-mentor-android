package com.karetskikh.chessmentor.lessons

import com.karetskikh.chessmentor.core.ChessGame
import com.karetskikh.chessmentor.core.ChessMove

data class LessonStep(val uci: String, val explanation: String)
data class OpeningLesson(val id: String, val title: String, val summary: String, val steps: List<LessonStep>) {
    fun validate(): Boolean {
        val game=ChessGame()
        for(step in steps){
            if(step.explanation.isBlank() || step.uci.length !in 4..5)return false
            val move=ChessMove(step.uci.substring(0,2),step.uci.substring(2,4),step.uci.getOrNull(4))
            if(move !in game.legalMoves())return false
            game.play(move)
        }
        return true
    }
}
data class OpeningExercise(val lessonId:String,val afterPly:Int,val expectedUci:String,val explanation:String)
object OpeningLessons {
    val all=listOf(
        OpeningLesson("italian_a","Итальянская партия: спокойное развитие",
            "Быстро выводим фигуры и боремся за центр.",listOf(
                LessonStep("e2e4","Белые занимают центр пешкой и открывают диагональ слону."),
                LessonStep("e7e5","Чёрные оспаривают центральные поля."),
                LessonStep("g1f3","Конь атакует пешку e5 и развивается к центру."),
                LessonStep("b8c6","Конь защищает пешку e5 и контролирует d4."),
                LessonStep("f1c4","Слон выходит на активную диагональ и смотрит на f7."),
                LessonStep("f8c5","Чёрные симметрично развивают слона."),
                LessonStep("c2c3","Белые готовят продвижение d4."),
                LessonStep("g8f6","Чёрные развивают коня и атакуют пешку e4.")
            )),
        OpeningLesson("italian_b","Итальянская партия: два коня",
            "Учимся реагировать на раннюю атаку пешки e4.",listOf(
                LessonStep("e2e4","Занимаем центр и открываем линии."),
                LessonStep("e7e5","Чёрные отвечают борьбой за центр."),
                LessonStep("g1f3","Конь нападает на e5."),
                LessonStep("b8c6","Чёрные защищают e5."),
                LessonStep("f1c4","Слон нацеливается на f7."),
                LessonStep("g8f6","Второй конь атакует пешку e4."),
                LessonStep("d2d3","Белые надёжно защищают центр."),
                LessonStep("f8c5","Чёрные заканчивают развитие лёгких фигур.")
            )),
        OpeningLesson("spanish_a","Испанская партия: защита Морфи",
            "Давление на коня, который защищает пешку e5.",listOf(
                LessonStep("e2e4","Белые захватывают пространство в центре."),
                LessonStep("e7e5","Чёрные уравнивают влияние на центр."),
                LessonStep("g1f3","Конь атакует пешку e5."),
                LessonStep("b8c6","Конь защищает пешку e5."),
                LessonStep("f1b5","Слон связывает планы чёрных с защитой коня c6."),
                LessonStep("a7a6","Чёрные спрашивают слона о намерениях."),
                LessonStep("b5a4","Слон сохраняет давление на диагонали."),
                LessonStep("g8f6","Чёрные атакуют пешку e4.")
            )),
        OpeningLesson("spanish_b","Испанская партия: берлинская защита",
            "Раннее развитие коня на f6.",listOf(
                LessonStep("e2e4","Контролируем центр."),
                LessonStep("e7e5","Чёрные занимают симметричную позицию."),
                LessonStep("g1f3","Конь атакует пешку e5."),
                LessonStep("b8c6","Чёрные защищают центральную пешку."),
                LessonStep("f1b5","Слон оказывает давление на защитника e5."),
                LessonStep("g8f6","Берлинская защита: чёрные нападают на e4."),
                LessonStep("e1g1","Белые рокируют, защищая короля."),
                LessonStep("f6e4","Чёрные временно выигрывают центральную пешку.")
            )),
        OpeningLesson("sicilian_a","Сицилианская защита: открытый вариант",
            "Несимметричная борьба за центр.",listOf(
                LessonStep("e2e4","Белые занимают центр."),
                LessonStep("c7c5","Сицилианская защита: чёрные атакуют поле d4 сбоку."),
                LessonStep("g1f3","Белые развивают коня и готовят d4."),
                LessonStep("d7d6","Чёрные укрепляют центр и готовят развитие."),
                LessonStep("d2d4","Белые вскрывают центральные линии."),
                LessonStep("c5d4","Чёрные разменивают фланговую пешку на центральную."),
                LessonStep("f3d4","Конь возвращает пешку и занимает сильный центр."),
                LessonStep("g8f6","Чёрные развивают коня с нападением на e4.")
            )),
        OpeningLesson("sicilian_b","Сицилианская защита: вариант Алапина",
            "Белые готовят сильный пешечный центр.",listOf(
                LessonStep("e2e4","Белые начинают с центральной пешки."),
                LessonStep("c7c5","Чёрные выбирают сицилианскую структуру."),
                LessonStep("c2c3","Алапин: белые готовят d4 и прочный центр."),
                LessonStep("g8f6","Чёрные нападают на пешку e4."),
                LessonStep("e4e5","Белые прогоняют коня и получают пространство."),
                LessonStep("f6d5","Конь отходит на центральное поле."),
                LessonStep("d2d4","Белые создают пешечный центр."),
                LessonStep("c5d4","Чёрные разменивают пешки и открывают линию c.")
            ))
    )
    /** Five legal next-move exercises for every opening branch. */
    fun exercises(lesson:OpeningLesson):List<OpeningExercise> =
        lesson.steps.indices.filter { it>=2 }.take(5).map { index ->
            OpeningExercise(lesson.id,index,lesson.steps[index].uci,lesson.steps[index].explanation)
        }
    fun blackReplyExercises(lesson:OpeningLesson):List<OpeningExercise> =
        exercises(lesson).filter { it.afterPly%2==1 }
    fun byId(id:String)=all.firstOrNull{it.id==id}
}
