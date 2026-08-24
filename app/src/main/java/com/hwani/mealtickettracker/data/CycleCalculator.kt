package com.hwani.mealtickettracker.data

import java.time.LocalDate
import java.time.YearMonth

object CycleCalculator {
    fun cycleBounds(referenceDate: LocalDate, resetDay: Int): Pair<LocalDate, LocalDate> {
        val normalizedResetDay = resetDay.coerceIn(1, 31)
        val currentMonth = YearMonth.from(referenceDate)
        val startThisMonth = cycleStartForMonth(currentMonth, normalizedResetDay)
        val cycleStart = if (referenceDate.isBefore(startThisMonth)) {
            cycleStartForMonth(currentMonth.minusMonths(1), normalizedResetDay)
        } else {
            startThisMonth
        }
        val nextCycleStart = cycleStartForMonth(YearMonth.from(cycleStart).plusMonths(1), normalizedResetDay)
        return cycleStart to nextCycleStart.minusDays(1)
    }

    fun calculate(
        referenceDate: LocalDate,
        settings: AppSettings,
        usageByDate: Map<LocalDate, Int>,
    ): CycleSummary {
        val (cycleStart, cycleEnd) = cycleBounds(referenceDate, settings.resetDay)
        val usedTickets = usageByDate
            .filterKeys { date -> !date.isBefore(cycleStart) && !date.isAfter(cycleEnd) }
            .values
            .sumOf { count -> count.coerceAtLeast(0) }

        val remainingTickets = (settings.monthlyTickets - usedTickets).coerceAtLeast(0)
        val overusedTickets = (usedTickets - settings.monthlyTickets).coerceAtLeast(0)

        return CycleSummary(
            cycleStart = cycleStart,
            cycleEnd = cycleEnd,
            totalTickets = settings.monthlyTickets,
            usedTickets = usedTickets,
            remainingTickets = remainingTickets,
            overusedTickets = overusedTickets,
        )
    }

    fun isInCycle(date: LocalDate, referenceDate: LocalDate, resetDay: Int): Boolean {
        val (cycleStart, cycleEnd) = cycleBounds(referenceDate, resetDay)
        return !date.isBefore(cycleStart) && !date.isAfter(cycleEnd)
    }

    private fun cycleStartForMonth(month: YearMonth, resetDay: Int): LocalDate {
        val safeDay = resetDay.coerceAtMost(month.lengthOfMonth())
        return month.atDay(safeDay)
    }
}

