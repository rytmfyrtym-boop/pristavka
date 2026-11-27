package com.gamehub.app.ui.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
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
import com.gamehub.app.ui.theme.TextPrimary
import com.gamehub.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun ClickerGameScreen(
    wallet: WalletManager,
    onBack: () -> Unit,
) {
    val balance by wallet.balance.collectAsState()
    val tapPower by wallet.tapPower.collectAsState()
    var sessionEarned by remember { mutableLongStateOf(0L) }
    var autoClickerEnabled by remember { mutableStateOf(false) }

    val upgradeCost = tapPower * 50L
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "coinScale",
    )

    LaunchedEffect(autoClickerEnabled) {
        while (autoClickerEnabled) {
            delay(1000L)
            wallet.addCoins(1L)
            sessionEarned += 1L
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
        GameTopBar(title = "👆 Кликер", balance = balance, onBack = onBack)

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Заработано за сессию: +$sessionEarned 🪙",
            color = Green,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.weight(1f))

        // Главная монета для тапа
        Box(
            modifier = Modifier
                .size(210.dp)
                .scale(buttonScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Gold, Gold.copy(alpha = 0.55f), CardElevated),
                    ),
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                ) {
                    val gain = tapPower.toLong()
                    wallet.addCoins(gain)
                    sessionEarned += gain
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "🪙", fontSize = 68.sp)
                Text(
                    text = "+$tapPower",
                    color = BgDark,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Тапай по монете, чтобы копить баланс",
            color = TextSecondary,
            fontSize = 13.sp,
        )

        Spacer(modifier = Modifier.weight(1f))

        // Карточка улучшения силы тапа
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Сила тапа: +$tapPower за тап",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Следующий уровень: +${tapPower + 1} за тап",
                            color = TextSecondary,
                            fontSize = 13.sp,
                        )
                    }
                    Button(
                        onClick = { wallet.upgradeTapPower(upgradeCost) },
                        enabled = balance >= upgradeCost,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = BgDark,
                            disabledContainerColor = CardElevated,
                            disabledContentColor = TextSecondary,
                        ),
                    ) {
                        Text(
                            text = "Улучшить ($upgradeCost 🪙)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Автокликер
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, Cyan.copy(alpha = 0.3f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Авто-тап (+1 🪙/сек)",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Работает пока открыт кликер",
                        color = TextSecondary,
                        fontSize = 12.sp,
                    )
                }
                Switch(
                    checked = autoClickerEnabled,
                    onCheckedChange = { autoClickerEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BgDark,
                        checkedTrackColor = Cyan,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
