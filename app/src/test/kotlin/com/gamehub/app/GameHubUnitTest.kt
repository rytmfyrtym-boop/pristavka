package com.gamehub.app

import com.gamehub.app.model.GameId
import com.gamehub.app.model.HUB_GAMES
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameHubUnitTest {
    @Test
    fun hubGames_containsAllDefinedGames() {
        val ids = HUB_GAMES.map { it.id }.toSet()
        assertEquals(GameId.entries.toSet(), ids)
        assertTrue(HUB_GAMES.all { it.title.isNotBlank() && it.emoji.isNotBlank() })
    }
}
