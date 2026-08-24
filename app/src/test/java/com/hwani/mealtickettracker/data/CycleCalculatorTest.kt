package com.hwani.mealtickettracker.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CycleCalculatorTest {
    @Test
    fun cycleBounds_useConfiguredResetDayAfterResetPoint() {
        val (cycleStart, cycleEnd) = CycleCalculator.cycleBounds(
            referenceDate = LocalDate.of(2026, 7, 22),
            resetDay = 20,
        )

        assertEquals(LocalDate.of(2026, 7, 20), cycleStart)
        assertEquals(LocalDate.of(2026, 8, 19), cycleEnd)
    }

    @Test
    fun cycleBounds_clampLongResetDayToEndOfShortMonth() {
        val (cycleStart, cycleEnd) = CycleCalculator.cycleBounds(
            referenceDate = LocalDate.of(2026, 2, 28),
            resetDay = 31,
        )

        assertEquals(LocalDate.of(2026, 2, 28), cycleStart)
        assertEquals(LocalDate.of(2026, 3, 30), cycleEnd)
    }

    @Test
    fun calculate_countsOnlyUsageInsideCurrentCycle() {
        val summary = CycleCalculator.calculate(
            referenceDate = LocalDate.of(2026, 7, 22),
            settings = AppSettings(resetDay = 20, monthlyTickets = 10),
            usageByDate = mapOf(
                LocalDate.of(2026, 7, 19) to 2,
                LocalDate.of(2026, 7, 20) to 1,
                LocalDate.of(2026, 7, 21) to 3,
            ),
        )

        assertEquals(4, summary.usedTickets)
        assertEquals(6, summary.remainingTickets)
        assertEquals(0, summary.overusedTickets)
    }
}
