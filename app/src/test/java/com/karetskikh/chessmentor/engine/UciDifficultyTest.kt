package com.karetskikh.chessmentor.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UciDifficultyTest {
    @Test fun presetsAreOrderedAndValid() {
        val levels=UciProtocol.Difficulty.entries
        assertEquals(3,levels.size)
        assertTrue(levels.zipWithNext().all { (a,b) -> a.skill < b.skill && a.moveTimeMs < b.moveTimeMs })
        assertTrue(levels.all { it.skill in 0..20 && it.moveTimeMs in 50..60000 })
    }

    @Test fun configurationUsesSingleThreadAndLimitedHash() {
        for(level in UciProtocol.Difficulty.entries) {
            val commands=UciProtocol.difficultyCommands(level)
            assertTrue(commands.contains("setoption name Threads value 1"))
            assertTrue(commands.contains("setoption name Hash value 16"))
            assertTrue(commands.contains("setoption name Skill Level value ${level.skill}"))
        }
    }
}
