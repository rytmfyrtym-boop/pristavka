package com.gamehub.app.ui.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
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
import com.gamehub.app.ui.theme.Purple
import com.gamehub.app.ui.theme.Red
import com.gamehub.app.ui.theme.TextPrimary
import com.gamehub.app.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch

private data class WheelSegment(
    val label: String,
    val multiplier: Double,
    val color: Color,
)

private val WHEEL_SEGMENTS = listOf(
    WheelSegment("0x", 0.0, Color(0xFF333952)),
    WheelSegment("0.5x", 0.5, Color(0xFF3F51B5)),
    WheelSegment("1x", 1.0, Color(0xFF00838F)),
    WheelSegment("1.5x", 1.5, Color(0xFF2E7D32)),
    WheelSegment("2x", 2.0, Color(0xFF00BFA5)),
    WheelSegment("0x", 0.0, Color(0xFFC62828)),
    WheelSegment("3x", 3.0, Color(0xFF8E24AA)),
    WheelSegment("5x", 5.0, Color(0xFFFFA000)),
)

@Composable
fun WheelGameScreen(
    wallet: WalletManager,
    onBack: () -> Unit,
) {
    val balance by wallet.balance.collectAsState()
    val bets = remember { listOf(10L, 50L, 100L, 500L) }
    var selectedBet by remember { mutableLongStateOf(50L) }
    var isSpinning by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("Выберите ставку и крутите колесо!") }
    var resultColor by remember { mutableStateOf(TextSecondary) }

    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GameTopBar(title = "🎡 Колесо удачи", balance = balance, onBack = onBack)

        Spacer(modifier = Modifier.height(10.dp))

        // Указатель + Колесо
        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val diameter = size.minDimension - 24f
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                val arcSize = Size(diameter, diameter)
                val radius = diameter / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                val sweep = 360f / WHEEL_SEGMENTS.size

                rotate(degrees = rotation.value, pivot = center) {
                    WHEEL_SEGMENTS.forEachIndexed { index, segment ->
                        val startAngle = index * sweep
                        drawArc(
                            color = segment.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = true,
                            topLeft = topLeft,
                            size = arcSize,
                        )
                        drawArc(
                            color = BgDark,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = true,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = 3f),
                        )

                        val midRad = ((startAngle + sweep / 2f) * PI / 180.0).toFloat()
                        val textRadius = radius * 0.65f
                        val labelResult = textMeasurer.measure(
                            text = segment.label,
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                        )
                        val tx = center.x + textRadius * cos(midRad) - labelResult.size.width / 2f
                        val ty = center.y + textRadius * sin(midRad) - labelResult.size.height / 2f
                        drawText(
                            textLayoutResult = labelResult,
                            topLeft = Offset(tx, ty),
                        )
                    }
                }

                // Внешнее кольцо и центр
                drawCircle(
                    color = Gold,
                    radius = radius,
                    center = center,
                    style = Stroke(width = 6f),
                )
                drawCircle(
                    color = CardDark,
                    radius = 24f,
                    center = center,
                )
                drawCircle(
                    color = Gold,
                    radius = 24f,
                    center = center,
                    style = Stroke(width = 4f),
                )

                // Верхний треугольник-указатель (на 270 градусах)
                val pointerPath = Path().apply {
                    moveTo(center.x, 26f)
                    lineTo(center.x - 16f, 0f)
                    lineTo(center.x + 16f, 0f)
                    close()
                }
                drawPath(path = pointerPath, color = Gold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, resultColor.copy(alpha = 0.45f)),
        ) {
            Text(
                text = resultText,
                color = resultColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(14.dp),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Ставка:",
            color = TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.Start),
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            bets.forEach { bet ->
                val selected = bet == selectedBet
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !isSpinning) { selectedBet = bet },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) Purple else CardElevated,
                    border = BorderStroke(1.dp, if (selected) Gold else TextSecondary.copy(alpha = 0.2f)),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$bet 🪙",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                if (isSpinning) return@Button
                if (!wallet.spendCoins(selectedBet)) {
                    resultText = "Недостаточно монет для ставки $selectedBet 🪙!"
                    resultColor = Red
                    return@Button
                }

                isSpinning = true
                resultText = "Колесо крутится..."
                resultColor = Cyan
                wallet.recordGamePlayed()

                val targetIndex = Random.nextInt(WHEEL_SEGMENTS.size)
                val sweep = 360f / WHEEL_SEGMENTS.size
                val jitter = Random.nextFloat() * 24f - 12f
                val desiredMod = ((270f - (targetIndex * sweep + sweep / 2f) + jitter) % 360f + 360f) % 360f
                val currentMod = ((rotation.value % 360f) + 360f) % 360f
                val deltaMod = ((desiredMod - currentMod) + 360f) % 360f
                val targetAngle = rotation.value + 5f * 360f + deltaMod

                scope.launch {
                    rotation.animateTo(
                        targetValue = targetAngle,
                        animationSpec = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
                    )
                    val hit = WHEEL_SEGMENTS[targetIndex]
                    val payout = (selectedBet * hit.multiplier).toLong()
                    if (payout > 0L) {
                        wallet.addCoins(payout)
                    }
                    resultText = when {
                        payout > selectedBet -> "Победа ${hit.label}! Выигрыш: +$payout 🪙"
                        payout > 0L -> "Выпало ${hit.label}. Возврат: $payout 🪙"
                        else -> "Выпало 0x. Повезёт в следующий раз!"
                    }
                    resultColor = when {
                        payout > selectedBet -> Green
                        payout > 0L -> Gold
                        else -> Red
                    }
                    isSpinning = false
                }
            },
            enabled = !isSpinning && balance >= selectedBet,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Purple,
                contentColor = TextPrimary,
                disabledContainerColor = CardElevated,
                disabledContentColor = TextSecondary,
            ),
        ) {
            Text(
                text = if (isSpinning) "Крутим..." else "Крутить за $selectedBet 🪙",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
