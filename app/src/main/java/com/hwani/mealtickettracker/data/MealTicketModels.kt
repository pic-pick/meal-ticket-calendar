package com.hwani.mealtickettracker.data

import java.time.LocalDate

data class AppSettings(
    val resetDay: Int = 20,
    val monthlyTickets: Int = 20,
)

data class TrackerState(
    val settings: AppSettings = AppSettings(),
    val usageByDate: Map<LocalDate, Int> = emptyMap(),
)

data class CycleSummary(
    val cycleStart: LocalDate,
    val cycleEnd: LocalDate,
    val totalTickets: Int,
    val usedTickets: Int,
    val remainingTickets: Int,
    val overusedTickets: Int,
) {
    val fractionUsed: Float
        get() = if (totalTickets <= 0) {
            0f
        } else {
            (usedTickets.coerceAtMost(totalTickets).toFloat() / totalTickets.toFloat()).coerceIn(0f, 1f)
        }

    companion object {
        fun placeholder(): CycleSummary = CycleSummary(
            cycleStart = LocalDate.of(2000, 1, 1),
            cycleEnd = LocalDate.of(2000, 1, 1),
            totalTickets = AppSettings().monthlyTickets,
            usedTickets = 0,
            remainingTickets = AppSettings().monthlyTickets,
            overusedTickets = 0,
        )
    }
}

