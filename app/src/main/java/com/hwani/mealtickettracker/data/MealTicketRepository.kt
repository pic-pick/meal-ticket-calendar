package com.hwani.mealtickettracker.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hwani.mealtickettracker.widget.MealTicketGlanceWidget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.time.LocalDate

private val Context.mealTicketDataStore by preferencesDataStore(name = "meal_ticket_store")

class MealTicketRepository(private val context: Context) {
    private val applicationContext = context.applicationContext

    val trackerState: Flow<TrackerState> = applicationContext.mealTicketDataStore.data.map { preferences ->
        TrackerState(
            settings = AppSettings(
                resetDay = (preferences[ResetDayKey] ?: AppSettings().resetDay).coerceIn(1, 31),
                monthlyTickets = (preferences[MonthlyTicketCountKey] ?: AppSettings().monthlyTickets)
                    .coerceIn(1, 999),
            ),
            usageByDate = decodeUsageMap(preferences[UsageJsonKey].orEmpty()),
        )
    }

    suspend fun snapshot(): TrackerState = trackerState.first()

    suspend fun updateSettings(resetDay: Int, monthlyTickets: Int) {
        applicationContext.mealTicketDataStore.edit { preferences ->
            preferences[ResetDayKey] = resetDay.coerceIn(1, 31)
            preferences[MonthlyTicketCountKey] = monthlyTickets.coerceIn(1, 999)
        }
        MealTicketGlanceWidget.refreshAll(applicationContext)
    }

    suspend fun addUsage(date: LocalDate, amount: Int = 1) {
        mutateUsage { usage ->
            val existingCount = usage[date] ?: 0
            usage[date] = (existingCount + amount).coerceIn(0, 999)
        }
    }

    suspend fun setUsage(date: LocalDate, count: Int) {
        mutateUsage { usage ->
            val sanitizedCount = count.coerceIn(0, 999)
            if (sanitizedCount == 0) {
                usage.remove(date)
            } else {
                usage[date] = sanitizedCount
            }
        }
    }

    private suspend fun mutateUsage(updateBlock: (MutableMap<LocalDate, Int>) -> Unit) {
        applicationContext.mealTicketDataStore.edit { preferences ->
            val updatedUsage = decodeUsageMap(preferences[UsageJsonKey].orEmpty()).toMutableMap()
            updateBlock(updatedUsage)
            preferences[UsageJsonKey] = encodeUsageMap(updatedUsage)
        }
        MealTicketGlanceWidget.refreshAll(applicationContext)
    }

    private fun encodeUsageMap(usageByDate: Map<LocalDate, Int>): String {
        val payload = JSONObject()
        usageByDate
            .filterValues { count -> count > 0 }
            .toSortedMap()
            .forEach { (date, count) ->
                payload.put(date.toString(), count)
            }
        return payload.toString()
    }

    private fun decodeUsageMap(rawJson: String): Map<LocalDate, Int> {
        if (rawJson.isBlank()) return emptyMap()

        return runCatching {
            val decoded = mutableMapOf<LocalDate, Int>()
            val jsonObject = JSONObject(rawJson)
            val keys = jsonObject.keys()
            while (keys.hasNext()) {
                val rawDate = keys.next()
                val date = LocalDate.parse(rawDate)
                val count = jsonObject.optInt(rawDate, 0).coerceAtLeast(0)
                if (count > 0) {
                    decoded[date] = count
                }
            }
            decoded.toMap()
        }.getOrDefault(emptyMap())
    }

    private companion object {
        val ResetDayKey: Preferences.Key<Int> = intPreferencesKey("reset_day")
        val MonthlyTicketCountKey: Preferences.Key<Int> = intPreferencesKey("monthly_ticket_count")
        val UsageJsonKey: Preferences.Key<String> = stringPreferencesKey("usage_json")
    }
}

