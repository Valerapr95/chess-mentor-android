package com.karetskikh.chessmentor.lessons

import org.junit.Assert.*
import org.junit.Test

class OpeningLessonsTest {
    @Test fun allBranchesAreLegalAndAnnotated() {
        assertEquals(6,OpeningLessons.all.size)
        for(lesson in OpeningLessons.all) {
            assertTrue("Illegal line: "+lesson.id,lesson.validate())
            assertTrue("Too short: "+lesson.id,lesson.steps.size>=8)
            assertTrue(lesson.steps.all { it.explanation.length>15 })
        }
    }
    @Test fun fiveExercisesForEveryBranch() {
        for(lesson in OpeningLessons.all) {
            val exercises=OpeningLessons.exercises(lesson)
            assertEquals(5,exercises.size)
            for(exercise in exercises) {
                assertEquals(lesson.steps[exercise.afterPly].uci,exercise.expectedUci)
                assertTrue(exercise.explanation.isNotBlank())
            }
        }
    }
    @Test fun exactlyTwoBranchesPerOpening() {
        assertEquals(2,OpeningLessons.all.count{it.id.startsWith("italian_")})
        assertEquals(2,OpeningLessons.all.count{it.id.startsWith("spanish_")})
        assertEquals(2,OpeningLessons.all.count{it.id.startsWith("sicilian_")})
        assertEquals(OpeningLessons.all.size,OpeningLessons.all.map{it.id}.distinct().size)
    }
}
