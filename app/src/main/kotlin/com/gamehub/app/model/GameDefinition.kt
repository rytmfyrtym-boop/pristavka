package com.gamehub.app.model

enum class GameId {
    CLICKER,
    WHEEL,
    HILO,
    MINES,
    SNAKE,
    DOODLE_JUMP,
    FLAPPY_BIRD,
}

data class GameDefinition(
    val id: GameId,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accentHex: Long,
    val badge: String? = null,
)

/**
 * Единый реестр игр хаба. Чтобы добавить новую игру, достаточно
 * добавить элемент сюда и экран в навигацию.
 */
val HUB_GAMES: List<GameDefinition> = listOf(
    GameDefinition(
        id = GameId.DOODLE_JUMP,
        title = "Sky Jump",
        subtitle = "Прыжки, ивенты и босс",
        emoji = "🚀",
        accentHex = 0xFF007AFF,
        badge = "БОСС",
    ),
    GameDefinition(
        id = GameId.FLAPPY_BIRD,
        title = "Turbo Bird",
        subtitle = "Полёт, ивенты и дракон",
        emoji = "🐦",
        accentHex = 0xFFFF9500,
        badge = "БОСС",
    ),
    GameDefinition(
        id = GameId.CLICKER,
        title = "Кликер",
        subtitle = "Тапай и качай множитель",
        emoji = "👆",
        accentHex = 0xFFFF9500,
    ),
    GameDefinition(
        id = GameId.WHEEL,
        title = "Колесо удачи",
        subtitle = "Ставь и крути до 5x",
        emoji = "🎡",
        accentHex = 0xFFAF52DE,
    ),
    GameDefinition(
        id = GameId.HILO,
        title = "Больше-Меньше",
        subtitle = "Угадай следующее число",
        emoji = "🎲",
        accentHex = 0xFF007AFF,
    ),
    GameDefinition(
        id = GameId.MINES,
        title = "Сапёр",
        subtitle = "Алмазы и мины 5×5",
        emoji = "💣",
        accentHex = 0xFFFF3B30,
    ),
    GameDefinition(
        id = GameId.SNAKE,
        title = "Змейка",
        subtitle = "+15 🪙 за яблоко",
        emoji = "🐍",
        accentHex = 0xFF34C759,
    ),
)
