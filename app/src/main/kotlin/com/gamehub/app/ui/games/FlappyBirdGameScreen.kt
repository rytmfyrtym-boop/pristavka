package com.gamehub.app.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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

private const val FB_WORLD_W = 100f
private const val FB_WORLD_H = 150f
private const val BIRD_X = 24f

private enum class BirdEvent(val title: String, val color: Color) {
    HYPER_SPEED("⚡ Гипер-скорость — x2 монеты за трубы!", Gold),
    COIN_MAGNET("🧲 Магнит монет!", Cyan),
    MOON_GRAVITY("🌙 Лунная гравитация!", Purple),
}

private data class PipePair(
    var x: Float,
    val gapY: Float,
    val gapHalf: Float = 20f,
    val width: Float = 13f,
    var scored: Boolean = false,
)

private data class BirdOrb(
    var x: Float,
    var y: Float,
    val isShield: Boolean = false,
)

private data class BirdProjectile(
    var x: Float,
    var y: Float,
)

private data class DragonBoss(
    val x: Float = 84f,
    var y: Float = 75f,
    var vy: Float = 0.75f,
    var hp: Int = 12,
    val maxHp: Int = 12,
)

@Composable
fun FlappyBirdGameScreen(
    wallet: WalletManager,
    onBack: () -> Unit,
) {
    val balance by wallet.balance.collectAsState()

    var isPlaying by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var sessionCoins by remember { mutableLongStateOf(0L) }

    var birdY by remember { mutableFloatStateOf(72f) }
    var birdVy by remember { mutableFloatStateOf(0f) }
    var hasShield by remember { mutableStateOf(false) }
    var invulnMs by remember { mutableIntStateOf(0) }

    var pipes by remember { mutableStateOf<List<PipePair>>(emptyList()) }
    var orbs by remember { mutableStateOf<List<BirdOrb>>(emptyList()) }
    var boss by remember { mutableStateOf<DragonBoss?>(null) }
    var birdShots by remember { mutableStateOf<List<BirdProjectile>>(emptyList()) }
    var fireballs by remember { mutableStateOf<List<BirdProjectile>>(emptyList()) }

    var activeEvent by remember { mutableStateOf<BirdEvent?>(null) }
    var eventTimerMs by remember { mutableIntStateOf(0) }
    var nextEventScore by remember { mutableIntStateOf(6) }
    var nextBossScore by remember { mutableIntStateOf(10) }
    var bannerText by remember { mutableStateOf<String?>(null) }
    var renderTick by remember { mutableIntStateOf(0) }

    fun spawnPipe(x: Float): PipePair {
        val gapY = Random.nextFloat() * 70f + 40f
        return PipePair(x = x, gapY = gapY)
    }

    fun startGame() {
        birdY = 72f
        birdVy = -1.35f
        hasShield = false
        invulnMs = 0
        score = 0
        sessionCoins = 0L
        pipes = listOf(spawnPipe(95f), spawnPipe(148f), spawnPipe(201f))
        orbs = listOf(BirdOrb(x = 95f + 6.5f, y = 70f, isShield = false))
        boss = null
        birdShots = emptyList()
        fireballs = emptyList()
        activeEvent = null
        eventTimerMs = 0
        nextEventScore = 6
        nextBossScore = 10
        bannerText = null
        gameOver = false
        isPlaying = true
        wallet.recordGamePlayed()
    }

    fun flap() {
        if (!isPlaying) return
        birdVy = if (activeEvent == BirdEvent.MOON_GRAVITY) -1.35f else -1.75f
    }

    LaunchedEffect(isPlaying) {
        var shotCooldown = 0
        var fireballCooldown = 0
        var bannerCooldown = 0

        while (isPlaying) {
            delay(16L)

            if (invulnMs > 0) invulnMs -= 16
            if (bannerCooldown > 0) {
                bannerCooldown -= 16
                if (bannerCooldown <= 0) bannerText = null
            }
            if (activeEvent != null) {
                eventTimerMs -= 16
                if (eventTimerMs <= 0) activeEvent = null
            }

            // Физика птицы
            val gravity = if (activeEvent == BirdEvent.MOON_GRAVITY) 0.055f else 0.088f
            birdVy += gravity
            birdY += birdVy

            val speed = if (activeEvent == BirdEvent.HYPER_SPEED) 1.05f else 0.72f
            val pipeList = pipes.toMutableList()
            val orbList = orbs.toMutableList()
            val shotList = birdShots.toMutableList()
            val fbList = fireballs.toMutableList()

            // Трубы движутся, пока нет босса
            if (boss == null) {
                for (p in pipeList) {
                    p.x -= speed
                    if (!p.scored && p.x + p.width < BIRD_X) {
                        p.scored = true
                        score += 1
                        val reward = if (activeEvent == BirdEvent.HYPER_SPEED) 10L else 5L
                        wallet.addCoins(reward)
                        sessionCoins += reward
                    }
                }
                pipeList.removeAll { it.x + it.width < -5f }
                while (pipeList.size < 3) {
                    val maxX = pipeList.maxOfOrNull { it.x } ?: 90f
                    val np = spawnPipe(maxOf(maxX + 52f, 108f))
                    pipeList.add(np)
                    val isShieldOrb = Random.nextInt(100) < 18
                    orbList.add(BirdOrb(x = np.x + np.width / 2f, y = np.gapY, isShield = isShieldOrb))
                }
            }

            // Монеты и щиты
            for (o in orbList) {
                o.x -= speed
                if (activeEvent == BirdEvent.COIN_MAGNET && !o.isShield && abs(o.x - BIRD_X) < 35f) {
                    o.x += (BIRD_X - o.x) * 0.14f
                    o.y += (birdY - o.y) * 0.14f
                }
            }
            orbList.removeAll { o ->
                val hit = abs(o.x - BIRD_X) < 5.5f && abs(o.y - birdY) < 5.5f
                if (hit) {
                    if (o.isShield) {
                        hasShield = true
                        bannerText = "🛡️ Щит активирован!"
                        bannerCooldown = 1600
                    } else {
                        wallet.addCoins(10L)
                        sessionCoins += 10L
                    }
                }
                hit || o.x < -6f
            }

            // Запуск случайных ивентов каждые 6 очков
            if (score >= nextEventScore && boss == null) {
                val ev = BirdEvent.entries.random()
                activeEvent = ev
                eventTimerMs = 7000
                nextEventScore += 6
            }

            // Босс каждые 10 очков
            if (score >= nextBossScore && boss == null) {
                boss = DragonBoss(hp = 12, maxHp = 12)
                pipeList.clear()
                nextBossScore += 10
                bannerText = "🐉 Босс: Кибер-Дракон!"
                bannerCooldown = 2200
            }

            // Логика босса-дракона
            val activeBoss = boss
            if (activeBoss != null) {
                activeBoss.y += activeBoss.vy
                if (activeBoss.y <= 22f || activeBoss.y >= FB_WORLD_H - 22f) {
                    activeBoss.vy = -activeBoss.vy
                }

                shotCooldown -= 16
                if (shotCooldown <= 0) {
                    shotList.add(BirdProjectile(BIRD_X + 5f, birdY))
                    shotCooldown = 380
                }

                fireballCooldown -= 16
                if (fireballCooldown <= 0) {
                    fbList.add(BirdProjectile(activeBoss.x - 8f, activeBoss.y))
                    fireballCooldown = 1100
                }
            }

            for (s in shotList) s.x += 2.6f
            for (fb in fbList) fb.x -= 1.35f

            shotList.removeAll { s ->
                val b = boss
                if (b != null && abs(s.x - b.x) < 9f && abs(s.y - b.y) < 11f) {
                    b.hp -= 1
                    if (b.hp <= 0) {
                        boss = null
                        fbList.clear()
                        hasShield = true
                        wallet.addCoins(200L)
                        sessionCoins += 200L
                        bannerText = "🏆 Дракон побеждён! +200 🪙 и 🛡️"
                        bannerCooldown = 2500
                        pipeList.add(spawnPipe(115f))
                        pipeList.add(spawnPipe(168f))
                    }
                    true
                } else {
                    s.x > FB_WORLD_W + 5f
                }
            }

            // Коллизия с трубами, границами и огненными шарами
            var collided = birdY < 3f || birdY > FB_WORLD_H - 3f
            if (!collided && invulnMs <= 0) {
                for (p in pipeList) {
                    if (BIRD_X + 3.4f > p.x && BIRD_X - 3.4f < p.x + p.width) {
                        if (birdY - 3.4f < p.gapY - p.gapHalf || birdY + 3.4f > p.gapY + p.gapHalf) {
                            collided = true
                            break
                        }
                    }
                }
            }
            if (!collided && invulnMs <= 0) {
                val fbHit = fbList.any { abs(it.x - BIRD_X) < 5.2f && abs(it.y - birdY) < 5.2f }
                if (fbHit) collided = true
            }
            fbList.removeAll { it.x < -5f }

            if (collided) {
                if (hasShield && birdY in 4f..(FB_WORLD_H - 4f)) {
                    hasShield = false
                    invulnMs = 1500
                    bannerText = "🛡️ Щит спас от столкновения!"
                    bannerCooldown = 1500
                } else {
                    isPlaying = false
                    gameOver = true
                }
            }

            pipes = pipeList
            orbs = orbList
            birdShots = shotList
            fireballs = fbList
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
        GameTopBar(title = "🐦 Turbo Bird", balance = balance, onBack = onBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Счёт: $score" + if (hasShield) "  🛡️" else "",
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
                            text = "🐉 Кибер-Дракон",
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
                        colors = listOf(Color(0xFFDFF2FF), Color(0xFFF9FCFF)),
                    ),
                )
                .border(1.dp, HairlineBorder, RoundedCornerShape(24.dp))
                .pointerInput(Unit) {
                    detectTapGestures { flap() }
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                @Suppress("UNUSED_VARIABLE")
                val tick = renderTick
                val sx = size.width / FB_WORLD_W
                val sy = size.height / FB_WORLD_H

                // Трубы
                pipes.forEach { p ->
                    val topH = (p.gapY - p.gapHalf).coerceAtLeast(0f)
                    val bottomY = p.gapY + p.gapHalf
                    val bottomH = (FB_WORLD_H - bottomY).coerceAtLeast(0f)

                    drawRoundRect(
                        color = Green,
                        topLeft = Offset(p.x * sx, 0f),
                        size = Size(p.width * sx, topH * sy),
                        cornerRadius = CornerRadius(14f, 14f),
                    )
                    drawRoundRect(
                        color = Green,
                        topLeft = Offset(p.x * sx, bottomY * sy),
                        size = Size(p.width * sx, bottomH * sy),
                        cornerRadius = CornerRadius(14f, 14f),
                    )
                }

                // Монеты и щиты
                orbs.forEach { o ->
                    drawCircle(
                        color = if (o.isShield) Cyan else Gold,
                        radius = 2.6f * sx,
                        center = Offset(o.x * sx, o.y * sy),
                    )
                    if (o.isShield) {
                        drawCircle(
                            color = Color.White,
                            radius = 1.1f * sx,
                            center = Offset(o.x * sx, o.y * sy),
                        )
                    }
                }

                // Выстрелы птицы
                birdShots.forEach { s ->
                    drawCircle(
                        color = Cyan,
                        radius = 1.6f * sx,
                        center = Offset(s.x * sx, s.y * sy),
                    )
                }

                // Огненные шары дракона
                fireballs.forEach { fb ->
                    drawCircle(
                        color = Red,
                        radius = 2.6f * sx,
                        center = Offset(fb.x * sx, fb.y * sy),
                    )
                }

                // Босс-Дракон
                boss?.let { b ->
                    drawRoundRect(
                        color = Red,
                        topLeft = Offset((b.x - 8f) * sx, (b.y - 10f) * sy),
                        size = Size(16f * sx, 20f * sy),
                        cornerRadius = CornerRadius(24f, 24f),
                    )
                    drawCircle(
                        color = Gold,
                        radius = 2.2f * sx,
                        center = Offset((b.x - 3f) * sx, (b.y - 3f) * sy),
                    )
                }

                // Щит вокруг птицы
                if (hasShield || invulnMs > 0) {
                    drawCircle(
                        color = Cyan.copy(alpha = 0.25f),
                        radius = 6.0f * sx,
                        center = Offset(BIRD_X * sx, birdY * sy),
                    )
                }

                // Птица
                drawCircle(
                    color = Gold,
                    radius = 3.8f * sx,
                    center = Offset(BIRD_X * sx, birdY * sy),
                )
                drawCircle(
                    color = Color.White,
                    radius = 1.4f * sx,
                    center = Offset((BIRD_X + 1.4f) * sx, (birdY - 1.0f) * sy),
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
                            text = if (gameOver) "Полёт завершён!" else "🐦 Turbo Bird",
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (gameOver) {
                                "Счёт: $score · Заработано: +$sessionCoins 🪙"
                            } else {
                                "Нажимай на экран чтобы взлететь.\nИвенты каждые 6 труб, босс каждые 10 (+200 🪙)!"
                            },
                            color = TextSecondary,
                            fontSize = 13.sp,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { startGame() },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Gold,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(
                                text = if (gameOver) "Летать снова" else "Старт",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
