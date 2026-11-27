package com.gamehub.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Локальное хранилище внутриигрового баланса и статистики игрока.
 * Все игры хаба читают и обновляют баланс через этот единый менеджер.
 */
class WalletManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _balance = MutableStateFlow(prefs.getLong(KEY_BALANCE, DEFAULT_BALANCE))
    val balance: StateFlow<Long> = _balance.asStateFlow()

    private val _tapPower = MutableStateFlow(prefs.getInt(KEY_TAP_POWER, DEFAULT_TAP_POWER))
    val tapPower: StateFlow<Int> = _tapPower.asStateFlow()

    private val _totalEarned = MutableStateFlow(prefs.getLong(KEY_TOTAL_EARNED, 0L))
    val totalEarned: StateFlow<Long> = _totalEarned.asStateFlow()

    private val _gamesPlayed = MutableStateFlow(prefs.getInt(KEY_GAMES_PLAYED, 0))
    val gamesPlayed: StateFlow<Int> = _gamesPlayed.asStateFlow()

    private val _lastBonusDay = MutableStateFlow(prefs.getLong(KEY_LAST_BONUS_DAY, 0L))
    val lastBonusDay: StateFlow<Long> = _lastBonusDay.asStateFlow()

    fun addCoins(amount: Long) {
        if (amount <= 0L) return
        val newBalance = _balance.value + amount
        val newTotal = _totalEarned.value + amount
        _balance.value = newBalance
        _totalEarned.value = newTotal
        prefs.edit()
            .putLong(KEY_BALANCE, newBalance)
            .putLong(KEY_TOTAL_EARNED, newTotal)
            .apply()
    }

    fun spendCoins(amount: Long): Boolean {
        if (amount <= 0L) return true
        val current = _balance.value
        if (current < amount) return false
        val newBalance = current - amount
        _balance.value = newBalance
        prefs.edit().putLong(KEY_BALANCE, newBalance).apply()
        return true
    }

    fun upgradeTapPower(cost: Long): Boolean {
        if (!spendCoins(cost)) return false
        val newPower = _tapPower.value + 1
        _tapPower.value = newPower
        prefs.edit().putInt(KEY_TAP_POWER, newPower).apply()
        return true
    }

    fun canClaimFreeBonus(): Boolean {
        val today = currentDayIndex()
        return _balance.value < LOW_BALANCE_THRESHOLD || _lastBonusDay.value < today
    }

    fun claimFreeBonus(): Long {
        if (!canClaimFreeBonus()) return 0L
        val today = currentDayIndex()
        _lastBonusDay.value = today
        prefs.edit().putLong(KEY_LAST_BONUS_DAY, today).apply()
        addCoins(FREE_BONUS_AMOUNT)
        return FREE_BONUS_AMOUNT
    }

    fun recordGamePlayed() {
        val updated = _gamesPlayed.value + 1
        _gamesPlayed.value = updated
        prefs.edit().putInt(KEY_GAMES_PLAYED, updated).apply()
    }

    private fun currentDayIndex(): Long = System.currentTimeMillis() / MILLIS_PER_DAY

    companion object {
        private const val PREFS_NAME = "gamehub_wallet"
        private const val KEY_BALANCE = "balance"
        private const val KEY_TAP_POWER = "tap_power"
        private const val KEY_TOTAL_EARNED = "total_earned"
        private const val KEY_GAMES_PLAYED = "games_played"
        private const val KEY_LAST_BONUS_DAY = "last_bonus_day"

        private const val DEFAULT_BALANCE = 1000L
        private const val DEFAULT_TAP_POWER = 1
        private const val LOW_BALANCE_THRESHOLD = 100L
        const val FREE_BONUS_AMOUNT = 500L
        private const val MILLIS_PER_DAY = 86_400_000L
    }
}
