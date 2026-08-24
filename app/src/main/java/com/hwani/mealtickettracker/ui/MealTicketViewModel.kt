package com.hwani.mealtickettracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hwani.mealtickettracker.data.AppSettings
import com.hwani.mealtickettracker.data.CycleCalculator
import com.hwani.mealtickettracker.data.CycleSummary
import com.hwani.mealtickettracker.data.MealTicketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class MealTicketUiState(
    val settings: AppSettings = AppSettings(),
    val usageByDate: Map<LocalDate, Int> = emptyMap(),
    val cycleSummary: CycleSummary = CycleSummary.placeholder(),
    val displayedMonth: YearMonth = YearMonth.now(),
    val todayCount: Int = 0,
    val isLoading: Boolean = true,
)

class MealTicketViewModel(
    private val repository: MealTicketRepository,
) : ViewModel() {
    private val displayedMonth = MutableStateFlow(YearMonth.now())

    val uiState: StateFlow<MealTicketUiState> = combine(
        repository.trackerState,
        displayedMonth,
    ) { trackerState, month ->
        val today = LocalDate.now()
        MealTicketUiState(
            settings = trackerState.settings,
            usageByDate = trackerState.usageByDate,
            cycleSummary = CycleCalculator.calculate(
                referenceDate = today,
                settings = trackerState.settings,
                usageByDate = trackerState.usageByDate,
            ),
            displayedMonth = month,
            todayCount = trackerState.usageByDate[today] ?: 0,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MealTicketUiState(),
    )

    fun showPreviousMonth() {
        displayedMonth.update { currentMonth -> currentMonth.minusMonths(1) }
    }

    fun showNextMonth() {
        displayedMonth.update { currentMonth -> currentMonth.plusMonths(1) }
    }

    fun jumpToCurrentMonth() {
        displayedMonth.value = YearMonth.now()
    }

    fun addUsageForToday() {
        viewModelScope.launch {
            repository.addUsage(LocalDate.now())
        }
    }

    fun subtractUsageForToday() {
        viewModelScope.launch {
            repository.addUsage(LocalDate.now(), amount = -1)
        }
    }

    fun saveUsage(date: LocalDate, count: Int) {
        viewModelScope.launch {
            repository.setUsage(date, count)
        }
    }

    fun saveSettings(resetDay: Int, monthlyTickets: Int) {
        viewModelScope.launch {
            repository.updateSettings(resetDay = resetDay, monthlyTickets = monthlyTickets)
        }
    }

    class Factory(
        private val repository: MealTicketRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MealTicketViewModel::class.java)) {
                return MealTicketViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
