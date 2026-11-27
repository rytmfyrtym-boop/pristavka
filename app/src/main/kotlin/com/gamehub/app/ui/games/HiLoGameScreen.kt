package com.gamehub.app.ui.games

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

@Composable
fun HiLoGameScreen(
    wallet: WalletManager,
    onBack: () -> Unit,
) {
    val balance by wallet.balance.collectAsState()
    val bets = remember { listOf(10L, 50L, 100L, 500L) }
    var selectedBet by remember { mutableLongStateOf(50L) }
    var currentNumber by remember { mutableIntStateOf(Random.nextInt(1, 101)) }
    var streak by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("Угадайте, будет следующее число больше или меньше!") }
    var statusColor by remember { mutableStateOf(TextSecondary) }

    val higherCount = 100 - currentNumber
    val lowerCount = currentNumber - 1
    val higherMult = calculateHiLoMultiplier(higherCount)
    val lowerMult = calculateHiLoMultiplier(lowerCount)

    fun playGuess(guessHigher: Boolean) {
        val multiplier = if (guessHigher) higherMult else lowerMult
        if (multiplier <= 0.0) return
        if (!wallet.spendCoins(selectedBet)) {
            statusText = "Недостаточно монет для ставки $selectedBet 🪙!"
            statusColor = Red
            return
        }

        wallet.recordGamePlayed()
        var next = Random.nextInt(1, 100)
        if (next >= currentNumber) next += 1

        val won = if (guessHigher) next > currentNumber else next < currentNumber
        val previous = currentNumber
        currentNumber = next

        if (won) {
            val payout = (selectedBet * multiplier).roundToLong()
            wallet.addCoins(payout)
            streak += 1
            statusText = "Было $previous → выпало $next! Выигрыш: +$payout 🪙"
            statusColor = Green
        } else {
            streak = 0
            statusText = "Было $previous → выпало $next. Мимо!"
            statusColor = Red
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
        GameTopBar(title = "🎲 Больше-Меньше", balance = balance, onBack = onBack)

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Серия побед: $streak 🔥",
            color = Gold,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Карточка текущего числа
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(2.dp, Cyan.copy(alpha = 0.55f)),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Текущее число (1–100)",
                    color = TextSecondary,
                    fontSize = 13.sp,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = currentNumber.toString(),
                    color = Cyan,
                    fontSize = 72.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
        ) {
            Text(
                text = statusText,
                color = statusColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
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
                        .clickable { selectedBet = bet },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) Cyan.copy(alpha = 0.25f) else CardElevated,
                    border = BorderStroke(1.dp, if (selected) Cyan else TextSecondary.copy(alpha = 0.2f)),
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = { playGuess(guessHigher = false) },
                enabled = lowerCount > 0 && balance >= selectedBet,
                modifier = Modifier
                    .weight(1f)
                    .height(62.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Red,
                    contentColor = TextPrimary,
                    disabledContainerColor = CardElevated,
                    disabledContentColor = TextSecondary,
                ),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Меньше ▼", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text(
                        text = if (lowerCount > 0) "${lowerMult}x" else "—",
                        fontSize = 12.sp,
                    )
                }
            }

            Button(
                onClick = { playGuess(guessHigher = true) },
                enabled = higherCount > 0 && balance >= selectedBet,
                modifier = Modifier
                    .weight(1f)
                    .height(62.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Green,
                    contentColor = BgDark,
                    disabledContainerColor = CardElevated,
                    disabledContentColor = TextSecondary,
                ),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Больше ▲", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text(
                        text = if (higherCount > 0) "${higherMult}x" else "—",
                        fontSize = 12.sp,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun calculateHiLoMultiplier(winningCount: Int): Double {
    if (winningCount <= 0) return 0.0
    val prob = winningCount / 99.0
    val raw = (0.96 / prob).coerceIn(1.05, 12.0)
    return (raw * 100.0).roundToInt() / 100.0
}
