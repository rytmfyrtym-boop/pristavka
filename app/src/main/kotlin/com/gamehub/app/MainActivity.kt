package com.gamehub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.gamehub.app.data.WalletManager
import com.gamehub.app.model.GameId
import com.gamehub.app.ui.HubScreen
import com.gamehub.app.ui.games.ClickerGameScreen
import com.gamehub.app.ui.games.DoodleJumpGameScreen
import com.gamehub.app.ui.games.FlappyBirdGameScreen
import com.gamehub.app.ui.games.HiLoGameScreen
import com.gamehub.app.ui.games.MinesGameScreen
import com.gamehub.app.ui.games.SnakeGameScreen
import com.gamehub.app.ui.games.WheelGameScreen
import com.gamehub.app.ui.theme.BgDark
import com.gamehub.app.ui.theme.GameHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val wallet = remember { WalletManager(applicationContext) }
            var activeGame by remember { mutableStateOf<GameId?>(null) }

            BackHandler(enabled = activeGame != null) {
                activeGame = null
            }

            GameHubTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgDark,
                ) {
                    when (activeGame) {
                        null -> HubScreen(
                            wallet = wallet,
                            onSelectGame = { activeGame = it },
                        )
                        GameId.CLICKER -> ClickerGameScreen(
                            wallet = wallet,
                            onBack = { activeGame = null },
                        )
                        GameId.WHEEL -> WheelGameScreen(
                            wallet = wallet,
                            onBack = { activeGame = null },
                        )
                        GameId.HILO -> HiLoGameScreen(
                            wallet = wallet,
                            onBack = { activeGame = null },
                        )
                        GameId.MINES -> MinesGameScreen(
                            wallet = wallet,
                            onBack = { activeGame = null },
                        )
                        GameId.SNAKE -> SnakeGameScreen(
                            wallet = wallet,
                            onBack = { activeGame = null },
                        )
                        GameId.DOODLE_JUMP -> DoodleJumpGameScreen(
                            wallet = wallet,
                            onBack = { activeGame = null },
                        )
                        GameId.FLAPPY_BIRD -> FlappyBirdGameScreen(
                            wallet = wallet,
                            onBack = { activeGame = null },
                        )
                    }
                }
            }
        }
    }
}
