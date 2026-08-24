package com.hwani.mealtickettracker.widget

import android.content.Context
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.AndroidResourceImageProvider
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.unit.ColorProvider
import com.hwani.mealtickettracker.R
import com.hwani.mealtickettracker.data.CycleCalculator
import com.hwani.mealtickettracker.data.MealTicketRepository
import java.time.LocalDate
import kotlin.math.roundToInt

class MealTicketGlanceWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: androidx.glance.GlanceId) {
        val fallbackState = loadWidgetUiState(context)

        provideContent {
            GlanceTheme(colors = TicketWidgetColors) {
                WidgetContent(
                    usedTickets = currentState(UsedTicketsKey) ?: fallbackState.usedTickets,
                    remainingTickets = currentState(RemainingTicketsKey) ?: fallbackState.remainingTickets,
                    totalTickets = currentState(TotalTicketsKey) ?: fallbackState.totalTickets,
                )
            }
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            val widget = MealTicketGlanceWidget()
            val latestState = loadWidgetUiState(context)
            val manager = GlanceAppWidgetManager(context)
            manager.getGlanceIds(MealTicketGlanceWidget::class.java).forEach { glanceId ->
                widget.persistWidgetState(context, glanceId, latestState)
                widget.update(context, glanceId)
            }
        }

        suspend fun refresh(context: Context, glanceId: GlanceId) {
            val widget = MealTicketGlanceWidget()
            val latestState = loadWidgetUiState(context)
            widget.persistWidgetState(context, glanceId, latestState)
            widget.update(context, glanceId)
        }

        private suspend fun loadWidgetUiState(context: Context): WidgetUiState {
            val repository = MealTicketRepository(context)
            val snapshot = repository.snapshot()
            val today = LocalDate.now()
            val summary = CycleCalculator.calculate(today, snapshot.settings, snapshot.usageByDate)
            return WidgetUiState(
                usedTickets = summary.usedTickets,
                remainingTickets = summary.remainingTickets,
                totalTickets = (summary.usedTickets + summary.remainingTickets).coerceAtLeast(1),
            )
        }
    }

    private suspend fun persistWidgetState(
        context: Context,
        glanceId: GlanceId,
        state: WidgetUiState,
    ) {
        updateAppWidgetState(context, glanceId) { preferences ->
            preferences[UsedTicketsKey] = state.usedTickets
            preferences[RemainingTicketsKey] = state.remainingTickets
            preferences[TotalTicketsKey] = state.totalTickets
        }
    }
}

class MealTicketGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MealTicketGlanceWidget()
}

class AddTodayUsageAction : androidx.glance.appwidget.action.ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: androidx.glance.GlanceId,
        parameters: androidx.glance.action.ActionParameters,
    ) {
        MealTicketRepository(context).addUsage(LocalDate.now())
        MealTicketGlanceWidget.refresh(context, glanceId)
    }
}

@Composable
private fun WidgetContent(
    usedTickets: Int,
    remainingTickets: Int,
    totalTickets: Int,
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(78.dp)
                .appWidgetBackground()
                .cornerRadius(30.dp)
                .background(GlanceTheme.colors.surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.Start,
        ) {
            WidgetActionButton(
                iconRes = R.drawable.ic_widget_plus,
                contentDescription = "오늘 식권 1장 추가",
                onClick = actionRunCallback<AddTodayUsageAction>(),
                backgroundColor = GlanceTheme.colors.primary,
                contentColor = GlanceTheme.colors.onPrimary,
            )
            Spacer(modifier = GlanceModifier.width(12.dp))
            Column(
                modifier = GlanceModifier,
                verticalAlignment = Alignment.Vertical.CenterVertically,
                horizontalAlignment = Alignment.Horizontal.Start,
            ) {
                WidgetStatusBar(
                    iconRes = R.drawable.ic_widget_used,
                    contentDescription = "사용 식권",
                    value = usedTickets,
                    total = totalTickets,
                    fillColor = ColorProvider(Color(0xFF24C0DF)),
                    trackColor = GlanceTheme.colors.surfaceVariant,
                )
                Spacer(modifier = GlanceModifier.height(8.dp))
                WidgetStatusBar(
                    iconRes = R.drawable.ic_widget_remaining,
                    contentDescription = "남은 식권",
                    value = remainingTickets,
                    total = totalTickets,
                    fillColor = ColorProvider(Color(0xFF4F85F2)),
                    trackColor = GlanceTheme.colors.surfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WidgetActionButton(
    iconRes: Int,
    contentDescription: String,
    onClick: Action,
    backgroundColor: ColorProvider,
    contentColor: ColorProvider,
) {
    Box(
        modifier = GlanceModifier
            .size(56.dp)
            .cornerRadius(28.dp)
            .background(backgroundColor)
            .clickable(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = AndroidResourceImageProvider(iconRes),
            contentDescription = contentDescription,
            modifier = GlanceModifier.size(22.dp),
            colorFilter = androidx.glance.ColorFilter.tint(contentColor),
        )
    }
}

@Composable
private fun WidgetStatusBar(
    iconRes: Int,
    contentDescription: String,
    value: Int,
    total: Int,
    fillColor: ColorProvider,
    trackColor: ColorProvider,
) {
    val barWidth = 114
    val barHeight = 18
    val minimumFillWidth = 38
    val normalizedTotal = total.coerceAtLeast(1)
    val fillWidth = when {
        value <= 0 -> 0
        value >= normalizedTotal -> barWidth
        else -> (barWidth * (value.toFloat() / normalizedTotal)).roundToInt()
            .coerceIn(minimumFillWidth, barWidth)
    }

    Box(
        modifier = GlanceModifier
            .width(barWidth.dp)
            .height(barHeight.dp)
            .cornerRadius(12.dp)
            .background(trackColor),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (fillWidth > 0) {
            Box(
                modifier = GlanceModifier
                    .width(fillWidth.dp)
                    .height(barHeight.dp)
                    .cornerRadius(12.dp)
                    .background(fillColor),
            ) {}
        }
        Image(
            provider = AndroidResourceImageProvider(iconRes),
            contentDescription = contentDescription,
            modifier = GlanceModifier
                .padding(start = 8.dp)
                .size(10.dp),
        )
        Text(
            text = value.toString(),
            modifier = GlanceModifier.padding(start = 24.dp),
            style = TextStyle(
                color = ColorProvider(Color.White),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

private val TicketWidgetColors = ColorProviders(
    light = lightColorScheme(
        primary = Color(0xFF3B73EE),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDDE7FF),
        onPrimaryContainer = Color(0xFF0B1B46),
        secondary = Color(0xFF616B80),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE9EDF5),
        onSecondaryContainer = Color(0xFF1B2232),
        background = Color(0xFFF6F7FB),
        onBackground = Color(0xFF181B24),
        surface = Color(0xFFFBFBFE),
        onSurface = Color(0xFF181B24),
        surfaceVariant = Color(0xFFE8ECF4),
        onSurfaceVariant = Color(0xFF6B7386),
        outline = Color(0xFFD9DEE8),
    ),
    dark = darkColorScheme(
        primary = Color(0xFFACC4FF),
        onPrimary = Color(0xFF002E6A),
        primaryContainer = Color(0xFF0A3C96),
        onPrimaryContainer = Color(0xFFDCE7FF),
        secondary = Color(0xFFB9C2D9),
        onSecondary = Color(0xFF263046),
        secondaryContainer = Color(0xFF313B50),
        onSecondaryContainer = Color(0xFFE8EDF5),
        background = Color(0xFF10141C),
        onBackground = Color(0xFFE4E8F1),
        surface = Color(0xFF171B25),
        onSurface = Color(0xFFE4E8F1),
        surfaceVariant = Color(0xFF343D4E),
        onSurfaceVariant = Color(0xFFBEC6D7),
        outline = Color(0xFF7C8699),
    ),
)

private data class WidgetUiState(
    val usedTickets: Int,
    val remainingTickets: Int,
    val totalTickets: Int,
)

private val UsedTicketsKey = intPreferencesKey("widget_used_tickets")
private val RemainingTicketsKey = intPreferencesKey("widget_remaining_tickets")
private val TotalTicketsKey = intPreferencesKey("widget_total_tickets")
