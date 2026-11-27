package com.gamehub.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamehub.app.data.WalletManager
import com.gamehub.app.model.GameDefinition
import com.gamehub.app.model.GameId
import com.gamehub.app.model.HUB_GAMES
import com.gamehub.app.ui.theme.BgDark
import com.gamehub.app.ui.theme.CardDark
import com.gamehub.app.ui.theme.CardElevated
import com.gamehub.app.ui.theme.Cyan
import com.gamehub.app.ui.theme.Gold
import com.gamehub.app.ui.theme.Green
import com.gamehub.app.ui.theme.TextPrimary
import com.gamehub.app.ui.theme.TextSecondary

@Composable
fun HubScreen(
    wallet: WalletManager,
    onSelectGame: (GameId) -> Unit,
) {
    val balance by wallet.balance.collectAsState()
    val totalEarned by wallet.totalEarned.collectAsState()
    val gamesPlayed by wallet.gamesPlayed.collectAsState()
    val lastBonusDay by wallet.lastBonusDay.collectAsState()

    val canClaimBonus = remember(balance, lastBonusDay) { wallet.canClaimFreeBonus() }
    var bonusMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Заголовок и баланс
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "🎮 Игровой Хаб",
                    color = TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Общий баланс для всех игр",
                    color = TextSecondary,
                    fontSize = 13.sp,
                )
            }
            BalanceBadge(balance = balance)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Карточка статистики + бесплатный бонус
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, Cyan.copy(alpha = 0.25f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Всего заработано",
                            color = TextSecondary,
                            fontSize = 12.sp,
                        )
                        Text(
                            text = "🪙 $totalEarned",
                            color = Gold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Сыграно раундов",
                            color = TextSecondary,
                            fontSize = 12.sp,
                        )
                        Text(
                            text = "$gamesPlayed",
                            color = Cyan,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val claimed = wallet.claimFreeBonus()
                        bonusMessage = if (claimed > 0L) {
                            "Начислено +$claimed 🪙!"
                        } else {
                            "Бонус уже получен сегодня (или при балансе < 100 🪙)"
                        }
                    },
                    enabled = canClaimBonus,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green,
                        contentColor = BgDark,
                        disabledContainerColor = CardElevated,
                        disabledContentColor = TextSecondary,
                    ),
                ) {
                    Text(
                        text = if (canClaimBonus) {
                            "🎁 Забрать бесплатные +500 🪙"
                        } else {
                            "🎁 Бонус получен (доступен завтра или при < 100 🪙)"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                }

                if (bonusMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bonusMessage!!,
                        color = Green,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Игры (${HUB_GAMES.size})",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(HUB_GAMES, key = { it.id.name }) { game ->
                GameCard(game = game, onClick = { onSelectGame(game.id) })
            }
        }
    }
}

@Composable
private fun GameCard(
    game: GameDefinition,
    onClick: () -> Unit,
) {
    val accent = Color(game.accentHex)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(158.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.16f),
                            CardDark,
                        ),
                    ),
                )
                .padding(14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = game.emoji, fontSize = 26.sp)
                }

                Column {
                    Text(
                        text = game.title,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = game.subtitle,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun BalanceBadge(balance: Long, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = CardElevated,
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "🪙", fontSize = 16.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = balance.toString(),
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
fun GameTopBar(
    title: String,
    balance: Long,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onBack),
            shape = RoundedCornerShape(14.dp),
            color = CardElevated,
            border = BorderStroke(1.dp, TextSecondary.copy(alpha = 0.25f)),
        ) {
            Text(
                text = "← Хаб",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }

        Text(
            text = title,
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        BalanceBadge(balance = balance)
    }
}
