package com.gamehub.app.model

enum class GameId {
    CLICKER,
    WHEEL,
    HILO,
    MINES,
    SNAKE,
}

data class GameDefinition(
    val id: GameId,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accentHex: Long,
)

/**
 * Единый реестр игр хаба. Чтобы добавить новую игру, достаточно
 * добавить элемент сюда и экран в навигацию.
 */
val HUB_GAMES: List<GameDefinition> = listOf(
    GameDefinition(
        id = GameId.CLICKER,
        title = "Кликер",
        subtitle = "Тапай и качай множитель",
        emoji = "👆",
        accentHex = 0xFFFFC107,
    ),
    GameDefinition(
        id = GameId.WHEEL,
        title = "Колесо удачи",
        subtitle = "Ставь и крути до 5x",
        emoji = "🎡",
        accentHex = 0xFF9C27B0,
    ),
    GameDefinition(
        id = GameId.HILO,
        title = "Больше-Меньше",
        subtitle = "Угадай следующее число",
        emoji = "🎲",
        accentHex = 0xFF00E5FF,
    ),
    GameDefinition(
        id = GameId.MINES,
        title = "Сапёр",
        subtitle = "Собирай алмазы, избегай мин",
        emoji = "💣",
        accentHex = 0xFFFF5252,
    ),
    GameDefinition(
        id = GameId.SNAKE,
        title = "Змейка",
        subtitle = "+15 🪙 за каждое яблоко",
        emoji = "🐍",
        accentHex = 0xFF00E676,
    ),
)
