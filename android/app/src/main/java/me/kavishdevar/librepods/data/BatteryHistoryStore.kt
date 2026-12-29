package me.kavishdevar.librepods.data

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlin.math.abs

data class BatteryHistoryEntry(
    val sampledAt: Long,
    val left: Int?,
    val right: Int?,
    val case: Int?
)

object BatteryHistoryStore {
    private const val KEY = "battery_history_v1"
    private const val RETENTION_MS = 7L * 24 * 60 * 60 * 1000
    private const val MIN_SAMPLE_INTERVAL_MS = 15L * 60 * 1000
    private const val MAX_SAMPLE_COUNT = 336

    fun read(preferences: SharedPreferences): List<BatteryHistoryEntry> =
        preferences.getString(KEY, "").orEmpty()
            .lineSequence()
            .mapNotNull(::decode)
            .toList()

    fun record(
        preferences: SharedPreferences,
        battery: List<Battery>,
        now: Long = System.currentTimeMillis()
    ): List<BatteryHistoryEntry> {
        fun level(component: Int): Int? = battery
            .find { it.component == component && it.status != BatteryStatus.DISCONNECTED }
            ?.level?.coerceIn(0, 100)

        val entry = BatteryHistoryEntry(
            sampledAt = now,
            left = level(BatteryComponent.LEFT),
            right = level(BatteryComponent.RIGHT),
            case = level(BatteryComponent.CASE)
        )
        if (entry.left == null && entry.right == null && entry.case == null) return read(preferences)

        val cutoff = now - RETENTION_MS
        val history = read(preferences).filter { it.sampledAt >= cutoff }.toMutableList()
        val previous = history.lastOrNull()
        val changedEnough = previous != null && listOf(
            previous.left to entry.left,
            previous.right to entry.right,
            previous.case to entry.case
        ).any { (old, new) -> old != null && new != null && abs(old - new) >= 5 }

        if (previous != null && now - previous.sampledAt < MIN_SAMPLE_INTERVAL_MS && !changedEnough) {
            return history
        }
        if (previous != null && previous.left == entry.left && previous.right == entry.right && previous.case == entry.case) {
            return history
        }

        history += entry
        val trimmed = history.takeLast(MAX_SAMPLE_COUNT)
        preferences.edit { putString(KEY, trimmed.joinToString("\n", transform = ::encode)) }
        return trimmed
    }

    private fun encode(entry: BatteryHistoryEntry): String =
        listOf(entry.sampledAt, entry.left ?: -1, entry.right ?: -1, entry.case ?: -1).joinToString(",")

    private fun decode(line: String): BatteryHistoryEntry? {
        return try {
            val values = line.split(',').map(String::toLong)
            if (values.size != 4) null
            else {
                fun value(index: Int): Int? = values[index].toInt().takeIf { it in 0..100 }
                BatteryHistoryEntry(values[0], value(1), value(2), value(3))
            }
        } catch (_: Exception) {
            null
        }
    }
}
