package com.gamehub.app.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamehub.app.data.WalletManager
import com.gamehub.app.ui.GameTopBar
import com.gamehub.app.ui.theme.BgDark
import com.gamehub.app.ui.theme.CardDark
import com.gamehub.app.ui.theme.CardElevated
import com.gamehub.app.ui.theme.Cyan
import com.gamehub.app.ui.theme.Gold
import com.gamehub.app.ui.theme.Green
import com.gamehub.app.ui.theme.Red
import com.gamehub.app.ui.theme.TextPrimary
import com.gamehub.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private const val BOARD_SIZE = 15
private const val COINS_PER_APPLE = 15L

private data class GridPoint(val x: Int, val y: Int)

private enum class SnakeDirection(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun isOpposite(other: SnakeDirection): Boolean =
        dx + other.dx == 0 && dy + other.dy == 0
}

@Composable
fun SnakeGameScreen(
    wallet: WalletManager,
    onBack: () -> Unit,
) {
    val balance by wallet.balance.collectAsState()

    var snake by remember {
        mutableStateOf(listOf(GridPoint(7, 7), GridPoint(6, 7), GridPoint(5, 7)))
    }
    var direction by remember { mutableStateOf(SnakeDirection.RIGHT) }
    var pendingDirection by remember { mutableStateOf(SnakeDirection.RIGHT) }
    var apple by remember { mutableStateOf(GridPoint(11, 7)) }
    var isPlaying by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var sessionCoins by remember { mutableLongStateOf(0L) }

    fun spawnApple(occupied: List<GridPoint>): GridPoint {
        val occupiedSet = occupied.toSet()
        val free = buildList {
            for (x in 0 until BOARD_SIZE) {
                for (y in 0 until BOARD_SIZE) {
                    val p = GridPoint(x, y)
                    if (p !in occupiedSet) add(p)
                }
            }
        }
        return if (free.isEmpty()) GridPoint(0, 0) else free.random()
    }

    fun startGame() {
        val initial = listOf(GridPoint(7, 7), GridPoint(6, 7), GridPoint(5, 7))
        snake = initial
        direction = SnakeDirection.RIGHT
        pendingDirection = SnakeDirection.RIGHT
        apple = spawnApple(initial)
        score = 0
        sessionCoins = 0L
        gameOver = false
        isPlaying = true
        wallet.recordGamePlayed()
    }

    fun requestDirection(newDir: SnakeDirection) {
        if (!direction.isOpposite(newDir)) {
            pendingDirection = newDir
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(160L)
            direction = pendingDirection
            val head = snake.first()
            val nextHead = GridPoint(head.x + direction.dx, head.y + direction.dy)

            val hitWall = nextHead.x !in 0 until BOARD_SIZE || nextHead.y !in 0 until BOARD_SIZE
            val ateApple = nextHead == apple
            val bodyToCheck = if (ateApple) snake else snake.dropLast(1)
            val hitSelf = nextHead in bodyToCheck

            if (hitWall || hitSelf) {
                isPlaying = false
                gameOver = true
                break
            }

            val updatedSnake = if (ateApple) {
                listOf(nextHead) + snake
            } else {
                listOf(nextHead) + snake.dropLast(1)
            }
            snake = updatedSnake

            if (ateApple) {
                score += 1
                wallet.addCoins(COINS_PER_APPLE)
                sessionCoins += COINS_PER_APPLE
                apple = spawnApple(updatedSnake)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GameTopBar(title = "🐍 Змейка", balance = balance, onBack = onBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Яблок: $score",
                color = Cyan,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Заработано: +$sessionCoins 🪙",
                color = Gold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        // Игровое поле
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(CardDark)
                .border(2.dp, Green.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val cellW = size.width / BOARD_SIZE
                val cellH = size.height / BOARD_SIZE

                // Сетка
                for (i in 1 until BOARD_SIZE) {
                    val x = i * cellW
                    val y = i * cellH
                    drawLine(
                        color = CardElevated,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f,
                    )
                    drawLine(
                        color = CardElevated,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                }

                // Яблоко
                drawCircle(
                    color = Red,
                    radius = (minOf(cellW, cellH) * 0.38f),
                    center = Offset(
                        apple.x * cellW + cellW / 2f,
                        apple.y * cellH + cellH / 2f,
                    ),
                )

                // Змейка
                snake.forEachIndexed { index, pt ->
                    val pad = 2f
                    drawRoundRect(
                        color = if (index == 0) Cyan else Green,
                        topLeft = Offset(pt.x * cellW + pad, pt.y * cellH + pad),
                        size = Size(cellW - pad * 2, cellH - pad * 2),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                }
            }

            if (!isPlaying) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BgDark.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (gameOver) "Игра окончена!" else "Змейка (+$COINS_PER_APPLE 🪙 за яблоко)",
                            color = if (gameOver) Red else TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (gameOver) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Итог: $score 🍎 (+$sessionCoins 🪙)",
                                color = Gold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { startGame() },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Green,
                                contentColor = BgDark,
                            ),
                        ) {
                            Text(
                                text = if (gameOver) "Играть снова" else "Старт",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Экранный D-pad
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            DpadButton(label = "▲", onClick = { requestDirection(SnakeDirection.UP) })
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                DpadButton(label = "◄", onClick = { requestDirection(SnakeDirection.LEFT) })
                DpadButton(label = "▼", onClick = { requestDirection(SnakeDirection.DOWN) })
                DpadButton(label = "►", onClick = { requestDirection(SnakeDirection.RIGHT) })
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun DpadButton(
    label: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(width = 74.dp, height = 52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CardElevated,
            contentColor = TextPrimary,
        ),
        border = BorderStroke(1.dp, TextSecondary.copy(alpha = 0.25f)),
    ) {
        Text(text = label, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
