package com.gamehub.app.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import kotlin.math.roundToLong

private const val GRID_CELLS = 25

@Composable
fun MinesGameScreen(
    wallet: WalletManager,
    onBack: () -> Unit,
) {
    val balance by wallet.balance.collectAsState()
    val bets = remember { listOf(10L, 50L, 100L, 500L) }
    val mineOptions = remember { listOf(3, 5, 10) }

    var selectedBet by remember { mutableLongStateOf(50L) }
    var selectedMines by remember { mutableIntStateOf(3) }

    var roundActive by remember { mutableStateOf(false) }
    var roundOver by remember { mutableStateOf(false) }
    var minePositions by remember { mutableStateOf(emptySet<Int>()) }
    var revealedCells by remember { mutableStateOf(emptySet<Int>()) }
    var safeFound by remember { mutableIntStateOf(0) }
    var currentMultiplier by remember { mutableDoubleStateOf(1.0) }
    var activeBet by remember { mutableLongStateOf(0L) }
    var statusText by remember { mutableStateOf("Выберите ставку, мины и нажмите «Начать»") }
    var statusColor by remember { mutableStateOf(TextSecondary) }

    fun startRound() {
        if (!wallet.spendCoins(selectedBet)) {
            statusText = "Недостаточно монет для ставки $selectedBet 🪙!"
            statusColor = Red
            return
        }
        wallet.recordGamePlayed()
        minePositions = (0 until GRID_CELLS).shuffled().take(selectedMines).toSet()
        revealedCells = emptySet()
        safeFound = 0
        currentMultiplier = 1.0
        activeBet = selectedBet
        roundActive = true
        roundOver = false
        statusText = "Открывайте клетки — ищите 💎 и избегайте 💣!"
        statusColor = Cyan
    }

    fun cashOut() {
        if (!roundActive || safeFound == 0) return
        val payout = (activeBet * currentMultiplier).roundToLong()
        wallet.addCoins(payout)
        roundActive = false
        roundOver = true
        statusText = "Забрано +$payout 🪙 (множитель ${"%.2f".format(currentMultiplier)}x)!"
        statusColor = Green
    }

    fun onTileTap(index: Int) {
        if (!roundActive || index in revealedCells) return
        val newRevealed = revealedCells + index
        revealedCells = newRevealed

        if (index in minePositions) {
            roundActive = false
            roundOver = true
            statusText = "Бум! Вы попали на мину 💣"
            statusColor = Red
        } else {
            val newSafe = safeFound + 1
            safeFound = newSafe
            val remainingTotal = (GRID_CELLS - (newSafe - 1)).toDouble()
            val remainingSafe = (GRID_CELLS - selectedMines - (newSafe - 1)).toDouble()
            currentMultiplier *= (remainingTotal / remainingSafe) * 0.98

            val totalSafe = GRID_CELLS - selectedMines
            if (newSafe >= totalSafe) {
                cashOut()
            } else {
                val potential = (activeBet * currentMultiplier).roundToLong()
                statusText = "Найдено 💎: $newSafe | Множитель: ${"%.2f".format(currentMultiplier)}x ($potential 🪙)"
                statusColor = Gold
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
        GameTopBar(title = "💣 Сапёр", balance = balance, onBack = onBack)

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = statusText,
            color = statusColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Поле 5x5
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (row in 0 until 5) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (col in 0 until 5) {
                        val idx = row * 5 + col
                        val isRevealed = idx in revealedCells
                        val isMine = idx in minePositions
                        val showFinalMine = roundOver && isMine

                        val tileColor = when {
                            isRevealed && isMine -> Red.copy(alpha = 0.85f)
                            isRevealed -> Green.copy(alpha = 0.25f)
                            showFinalMine -> Red.copy(alpha = 0.35f)
                            else -> CardDark
                        }
                        val borderColor = when {
                            isRevealed && isMine -> Red
                            isRevealed -> Green
                            showFinalMine -> Red.copy(alpha = 0.6f)
                            else -> CardElevated
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = roundActive && !isRevealed) { onTileTap(idx) },
                            shape = RoundedCornerShape(12.dp),
                            color = tileColor,
                            border = BorderStroke(1.5.dp, borderColor),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                val emoji = when {
                                    isRevealed && isMine -> "💣"
                                    isRevealed -> "💎"
                                    showFinalMine -> "💣"
                                    else -> ""
                                }
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Настройки ставки и мин (неактивны во время активного раунда)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "Ставка:", color = TextSecondary, fontSize = 12.sp)
            Text(text = "Мины: $selectedMines", color = TextSecondary, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            bets.forEach { bet ->
                val selected = bet == selectedBet
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !roundActive) { selectedBet = bet },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) Gold.copy(alpha = 0.25f) else CardElevated,
                    border = BorderStroke(1.dp, if (selected) Gold else TextSecondary.copy(alpha = 0.2f)),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$bet",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            mineOptions.forEach { mines ->
                val selected = mines == selectedMines
                Surface(
                    modifier = Modifier
                        .weight(0.8f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !roundActive) { selectedMines = mines },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) Red.copy(alpha = 0.35f) else CardElevated,
                    border = BorderStroke(1.dp, if (selected) Red else TextSecondary.copy(alpha = 0.2f)),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "💣$mines",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (roundActive) {
            val cashoutAmount = (activeBet * currentMultiplier).roundToLong()
            Button(
                onClick = { cashOut() },
                enabled = safeFound > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Green,
                    contentColor = BgDark,
                    disabledContainerColor = CardElevated,
                    disabledContentColor = TextSecondary,
                ),
            ) {
                Text(
                    text = if (safeFound > 0) "Забрать $cashoutAmount 🪙" else "Откройте хотя бы 1 клетку",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        } else {
            Button(
                onClick = { startRound() },
                enabled = balance >= selectedBet,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Red,
                    contentColor = TextPrimary,
                    disabledContainerColor = CardElevated,
                    disabledContentColor = TextSecondary,
                ),
            ) {
                Text(
                    text = if (roundOver) "Играть снова ($selectedBet 🪙)" else "Начать за $selectedBet 🪙",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }
}
