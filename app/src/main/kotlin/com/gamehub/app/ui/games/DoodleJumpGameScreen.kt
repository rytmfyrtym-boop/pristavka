package com.gamehub.app.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamehub.app.data.WalletManager
import com.gamehub.app.ui.GameTopBar
import com.gamehub.app.ui.theme.BgDark
import com.gamehub.app.ui.theme.CardDark
import com.gamehub.app.ui.theme.Cyan
import com.gamehub.app.ui.theme.Gold
import com.gamehub.app.ui.theme.Green
import com.gamehub.app.ui.theme.HairlineBorder
import com.gamehub.app.ui.theme.Purple
import com.gamehub.app.ui.theme.Red
import com.gamehub.app.ui.theme.TextPrimary
import com.gamehub.app.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.random.Random
import kotlinx.coroutines.delay

private const val DJ_WORLD_W = 100f
private const val DJ_WORLD_H = 160f

private enum class PlatformType { NORMAL, MOVING, BREAKABLE, SPRING }

private enum class SkyEvent(val title: String, val color: Color) {
    LOW_GRAVITY("🌌 Низкая гравитация — супер-прыжки!", Purple),
    COIN_RAIN("💰 Золотой дождь — бонус монет!", Gold),
    JETPACK("🚀 Турбо-ускорение!", Cyan),
}

private data class JumpPlatform(
    var x: Float,
    var y: Float,
    val width: Float = 20f,
    val type: PlatformType = PlatformType.NORMAL,
    var dir: Float = 0.55f,
    var broken: Boolean = false,
)

private data class SkyCoin(var x: Float, var y: Float)
private data class Shot(var x: Float, var y: Float)

private data class SkyBoss(
    var x: Float = 50f,
    var y: Float = 20f,
    var vx: Float = 0.7f,
    var hp: Int = 10,
    val maxHp: Int = 10,
)

@Composable
fun DoodleJumpGameScreen(
    wallet: WalletManager,
    onBack: () -> Unit,
) {
    val balance by wallet.balance.collectAsState()

    var isPlaying by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var heightScore by remember { mutableIntStateOf(0) }
    var sessionCoins by remember { mutableLongStateOf(0L) }
    var canvasWidthPx by remember { mutableFloatStateOf(1f) }

    var playerX by remember { mutableFloatStateOf(50f) }
    var playerY by remember { mutableFloatStateOf(128f) }
    var playerVy by remember { mutableFloatStateOf(-2.4f) }

    var platforms by remember { mutableStateOf<List<JumpPlatform>>(emptyList()) }
    var coins by remember { mutableStateOf<List<SkyCoin>>(emptyList()) }
    var boss by remember { mutableStateOf<SkyBoss?>(null) }
    var bossOrbs by remember { mutableStateOf<List<Shot>>(emptyList()) }
    var playerShots by remember { mutableStateOf<List<Shot>>(emptyList()) }

    var activeEvent by remember { mutableStateOf<SkyEvent?>(null) }
    var eventTimerMs by remember { mutableIntStateOf(0) }
    var nextEventScore by remember { mutableIntStateOf(400) }
    var nextBossScore by remember { mutableIntStateOf(800) }
    var bannerText by remember { mutableStateOf<String?>(null) }
    var renderTick by remember { mutableIntStateOf(0) }

    val leftInteraction = remember { MutableInteractionSource() }
    val rightInteraction = remember { MutableInteractionSource() }
    val leftPressed by leftInteraction.collectIsPressedAsState()
    val rightPressed by rightInteraction.collectIsPressedAsState()

    fun generatePlatform(y: Float, forceSafe: Boolean = false): JumpPlatform {
        val roll = if (forceSafe) 0 else Random.nextInt(100)
        val type = when {
            roll < 58 -> PlatformType.NORMAL
            roll < 78 -> PlatformType.MOVING
            roll < 90 -> PlatformType.BREAKABLE
            else -> PlatformType.SPRING
        }
        return JumpPlatform(
            x = Random.nextFloat() * (DJ_WORLD_W - 22f) + 1f,
            y = y,
            type = type,
            dir = if (Random.nextBoolean()) 0.55f else -0.55f,
        )
    }

    fun startGame() {
        val initialPlatforms = buildList {
            add(JumpPlatform(x = 38f, y = 144f, width = 24f, type = PlatformType.NORMAL))
            var y = 128f
            while (y > -20f) {
                add(generatePlatform(y, forceSafe = y > 90f))
                y -= Random.nextFloat() * 8f + 12f
            }
        }
        platforms = initialPlatforms
        coins = initialPlatforms.drop(1).filter { Random.nextInt(100) < 35 }
            .map { SkyCoin(it.x + it.width / 2f, it.y - 6f) }
        playerX = 50f
        playerY = 132f
        playerVy = -2.45f
        heightScore = 0
        sessionCoins = 0L
        boss = null
        bossOrbs = emptyList()
        playerShots = emptyList()
        activeEvent = null
        eventTimerMs = 0
        nextEventScore = 400
        nextBossScore = 800
        bannerText = null
        gameOver = false
        isPlaying = true
        wallet.recordGamePlayed()
    }

    LaunchedEffect(isPlaying) {
        var shotCooldown = 0
        var bossOrbCooldown = 0
        var bannerCooldown = 0

        while (isPlaying) {
            delay(16L)

            if (bannerCooldown > 0) {
                bannerCooldown -= 16
                if (bannerCooldown <= 0) bannerText = null
            }

            // Движение влево/вправо от кнопок
            if (leftPressed) playerX -= 1.55f
            if (rightPressed) playerX += 1.55f
            if (playerX < 0f) playerX += DJ_WORLD_W
            if (playerX > DJ_WORLD_W) playerX -= DJ_WORLD_W

            // Таймер активного ивента
            if (activeEvent != null) {
                eventTimerMs -= 16
                if (eventTimerMs <= 0) {
                    activeEvent = null
                }
            }

            // Гравитация и прыжки
            val gravity = when (activeEvent) {
                SkyEvent.LOW_GRAVITY -> 0.055f
                SkyEvent.JETPACK -> 0.04f
                else -> 0.088f
            }
            if (activeEvent == SkyEvent.JETPACK && playerVy > -2.6f) {
                playerVy = -2.6f
            } else {
                playerVy += gravity
            }
            playerY += playerVy

            // Обновление движущихся платформ
            val platList = platforms.toMutableList()
            for (p in platList) {
                if (p.type == PlatformType.MOVING) {
                    p.x += p.dir
                    if (p.x <= 1f || p.x + p.width >= DJ_WORLD_W - 1f) {
                        p.dir = -p.dir
                    }
                }
            }

            // Коллизия с платформами при падении
            if (playerVy > 0f) {
                for (p in platList) {
                    if (!p.broken &&
                        playerX in (p.x - 3f)..(p.x + p.width + 3f) &&
                        playerY + 4f in (p.y - 2f)..(p.y + 4.5f)
                    ) {
                        if (p.type == PlatformType.BREAKABLE) {
                            p.broken = true
                        }
                        playerVy = if (p.type == PlatformType.SPRING) -3.9f else -2.55f
                        break
                    }
                }
            }

            // Подъём камеры
            val coinList = coins.toMutableList()
            val orbList = bossOrbs.toMutableList()
            val shotList = playerShots.toMutableList()

            if (playerY < 68f) {
                val shift = 68f - playerY
                playerY = 68f
                heightScore += (shift * 2.2f).toInt()

                for (p in platList) p.y += shift
                for (c in coinList) c.y += shift
                for (o in orbList) o.y += shift

                platList.removeAll { it.y > DJ_WORLD_H + 10f || it.broken }
                while (platList.minOfOrNull { it.y } ?: 0f > 0f) {
                    val highestY = platList.minOfOrNull { it.y } ?: 40f
                    val newPlat = generatePlatform(highestY - (Random.nextFloat() * 8f + 12f))
                    platList.add(newPlat)
                    val coinChance = if (activeEvent == SkyEvent.COIN_RAIN) 85 else 30
                    if (Random.nextInt(100) < coinChance) {
                        coinList.add(SkyCoin(newPlat.x + newPlat.width / 2f, newPlat.y - 6f))
                    }
                }
            }

            // Сбор монет
            coinList.removeAll { c ->
                val hit = abs(c.x - playerX) < 6.5f && abs(c.y - playerY) < 6.5f
                if (hit) {
                    wallet.addCoins(10L)
                    sessionCoins += 10L
                }
                hit || c.y > DJ_WORLD_H + 8f
            }

            // Запуск случайных ивентов
            if (heightScore >= nextEventScore && boss == null) {
                val nextEv = SkyEvent.entries.random()
                activeEvent = nextEv
                eventTimerMs = 7000
                nextEventScore += 400
                if (nextEv == SkyEvent.COIN_RAIN) {
                    repeat(5) {
                        coinList.add(
                            SkyCoin(
                                x = Random.nextFloat() * 84f + 8f,
                                y = Random.nextFloat() * 55f + 10f,
                            ),
                        )
                    }
                }
            }

            // Появление босса каждые 800 высоты
            if (heightScore >= nextBossScore && boss == null) {
                boss = SkyBoss(hp = 10, maxHp = 10)
                nextBossScore += 800
                bannerText = "👾 Босс: Небесный Дрон!"
                bannerCooldown = 2200
            }

            // Логика босса
            val activeBoss = boss
            if (activeBoss != null) {
                activeBoss.x += activeBoss.vx
                if (activeBoss.x <= 12f || activeBoss.x >= DJ_WORLD_W - 12f) {
                    activeBoss.vx = -activeBoss.vx
                }

                shotCooldown -= 16
                if (shotCooldown <= 0) {
                    shotList.add(Shot(playerX, playerY - 5f))
                    shotCooldown = 420
                }

                bossOrbCooldown -= 16
                if (bossOrbCooldown <= 0) {
                    orbList.add(Shot(activeBoss.x, activeBoss.y + 7f))
                    bossOrbCooldown = 1150
                }
            }

            // Пули игрока и орбы босса
            for (s in shotList) s.y -= 2.9f
            for (o in orbList) o.y += 1.35f

            shotList.removeAll { s ->
                val b = boss
                if (b != null && abs(s.x - b.x) < 10f && abs(s.y - b.y) < 8f) {
                    b.hp -= 1
                    if (b.hp <= 0) {
                        boss = null
                        orbList.clear()
                        wallet.addCoins(150L)
                        sessionCoins += 150L
                        bannerText = "🏆 Босс побеждён! +150 🪙"
                        bannerCooldown = 2500
                    }
                    true
                } else {
                    s.y < -5f
                }
            }

            val hitByOrb = orbList.any { o ->
                abs(o.x - playerX) < 5.2f && abs(o.y - playerY) < 5.2f
            }
            orbList.removeAll { it.y > DJ_WORLD_H + 5f }

            platforms = platList
            coins = coinList
            bossOrbs = orbList
            playerShots = shotList

            if ((hitByOrb && activeEvent != SkyEvent.JETPACK) || playerY > DJ_WORLD_H + 8f) {
                isPlaying = false
                gameOver = true
            }

            renderTick += 1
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
        GameTopBar(title = "🚀 Sky Jump", balance = balance, onBack = onBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Высота: $heightScore м",
                color = Cyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Монеты: +$sessionCoins 🪙",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        // Индикатор босса или активного ивента
        val currentBoss = boss
        if (currentBoss != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                shape = RoundedCornerShape(14.dp),
                color = CardDark,
                border = BorderStroke(0.8.dp, Red.copy(alpha = 0.5f)),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "👾 Небесный Дрон",
                            color = Red,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${currentBoss.hp}/${currentBoss.maxHp} HP",
                            color = TextSecondary,
                            fontSize = 12.sp,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { currentBoss.hp / currentBoss.maxHp.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Red,
                        trackColor = Red.copy(alpha = 0.15f),
                    )
                }
            }
        } else if (activeEvent != null || bannerText != null) {
            val pillColor = activeEvent?.color ?: Green
            val pillLabel = bannerText ?: activeEvent!!.title
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                shape = RoundedCornerShape(50),
                color = pillColor.copy(alpha = 0.14f),
                border = BorderStroke(0.8.dp, pillColor.copy(alpha = 0.5f)),
            ) {
                Text(
                    text = pillLabel,
                    color = pillColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        // Игровое поле
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE8F2FF), Color(0xFFFFFFFF)),
                    ),
                )
                .border(1.dp, HairlineBorder, RoundedCornerShape(24.dp))
                .onSizeChanged { canvasWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (isPlaying) {
                            playerX += (dragAmount / canvasWidthPx) * DJ_WORLD_W
                            if (playerX < 0f) playerX += DJ_WORLD_W
                            if (playerX > DJ_WORLD_W) playerX -= DJ_WORLD_W
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Используем renderTick чтобы гарантировать перерисовку каждого кадра
                @Suppress("UNUSED_VARIABLE")
                val tick = renderTick
                val sx = size.width / DJ_WORLD_W
                val sy = size.height / DJ_WORLD_H

                // Платформы
                platforms.forEach { p ->
                    if (!p.broken) {
                        val color = when (p.type) {
                            PlatformType.NORMAL -> Green
                            PlatformType.MOVING -> Cyan
                            PlatformType.BREAKABLE -> Gold
                            PlatformType.SPRING -> Purple
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(p.x * sx, p.y * sy),
                            size = Size(p.width * sx, 3.2f * sy),
                            cornerRadius = CornerRadius(12f, 12f),
                        )
                    }
                }

                // Монеты
                coins.forEach { c ->
                    drawCircle(
                        color = Gold,
                        radius = 2.4f * sx,
                        center = Offset(c.x * sx, c.y * sy),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.7f),
                        radius = 1.0f * sx,
                        center = Offset((c.x - 0.5f) * sx, (c.y - 0.5f) * sy),
                    )
                }

                // Пули игрока
                playerShots.forEach { s ->
                    drawCircle(
                        color = Cyan,
                        radius = 1.6f * sx,
                        center = Offset(s.x * sx, s.y * sy),
                    )
                }

                // Орбы босса
                bossOrbs.forEach { o ->
                    drawCircle(
                        color = Red,
                        radius = 2.4f * sx,
                        center = Offset(o.x * sx, o.y * sy),
                    )
                }

                // Босс
                boss?.let { b ->
                    drawRoundRect(
                        color = Red,
                        topLeft = Offset((b.x - 9f) * sx, (b.y - 4.5f) * sy),
                        size = Size(18f * sx, 9f * sy),
                        cornerRadius = CornerRadius(24f, 24f),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 1.8f * sx,
                        center = Offset((b.x - 3.5f) * sx, b.y * sy),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 1.8f * sx,
                        center = Offset((b.x + 3.5f) * sx, b.y * sy),
                    )
                }

                // Игрок
                val playerColor = if (activeEvent == SkyEvent.JETPACK) Gold else Cyan
                drawCircle(
                    color = playerColor,
                    radius = 3.8f * sx,
                    center = Offset(playerX * sx, playerY * sy),
                )
                drawCircle(
                    color = Color.White,
                    radius = 1.4f * sx,
                    center = Offset((playerX + 1.1f) * sx, (playerY - 1.1f) * sy),
                )
            }

            if (!isPlaying) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.82f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text(
                            text = if (gameOver) "Полёт завершён!" else "🚀 Sky Jump",
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (gameOver) {
                                "Высота: $heightScore м · Заработано: +$sessionCoins 🪙"
                            } else {
                                "Свайпай по экрану или жми кнопки.\nИвенты каждые 400 м, босс каждые 800 м (+150 🪙)!"
                            },
                            color = TextSecondary,
                            fontSize = 13.sp,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { startGame() },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Cyan,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(
                                text = if (gameOver) "Играть снова" else "Взлететь",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Кнопки управления для удобной игры одной или двумя руками
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = { if (isPlaying) playerX = (playerX - 6f + DJ_WORLD_W) % DJ_WORLD_W },
                interactionSource = leftInteraction,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CardDark,
                    contentColor = TextPrimary,
                ),
                border = BorderStroke(0.8.dp, HairlineBorder),
            ) {
                Text(text = "◀ Влево", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
            Button(
                onClick = { if (isPlaying) playerX = (playerX + 6f) % DJ_WORLD_W },
                interactionSource = rightInteraction,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CardDark,
                    contentColor = TextPrimary,
                ),
                border = BorderStroke(0.8.dp, HairlineBorder),
            ) {
                Text(text = "Вправо ▶", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
