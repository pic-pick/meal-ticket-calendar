package com.hwani.mealtickettracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hwani.mealtickettracker.data.AppSettings
import com.hwani.mealtickettracker.data.CycleCalculator
import com.hwani.mealtickettracker.data.CycleSummary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

@Composable
fun MealTicketApp(viewModel: MealTicketViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MealTicketScreen(
        state = uiState,
        onAddTodayUsage = viewModel::addUsageForToday,
        onSubtractTodayUsage = viewModel::subtractUsageForToday,
        onSaveUsage = viewModel::saveUsage,
        onSaveSettings = viewModel::saveSettings,
        onPreviousMonth = viewModel::showPreviousMonth,
        onNextMonth = viewModel::showNextMonth,
        onJumpToCurrentMonth = viewModel::jumpToCurrentMonth,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MealTicketScreen(
    state: MealTicketUiState,
    onAddTodayUsage: () -> Unit,
    onSubtractTodayUsage: () -> Unit,
    onSaveUsage: (LocalDate, Int) -> Unit,
    onSaveSettings: (Int, Int) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToCurrentMonth: () -> Unit,
) {
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyPolicyDialog by rememberSaveable { mutableStateOf(false) }
    var editingDateIso by rememberSaveable { mutableStateOf<String?>(null) }
    val editingDate = editingDateIso?.let(LocalDate::parse)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(text = "식권 캘린더") },
                actions = {
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "설정 열기",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    SummaryCard(summary = state.cycleSummary)
                }
                item {
                    TodayActionCard(
                        todayCount = state.todayCount,
                        onAddUsage = onAddTodayUsage,
                        onSubtractUsage = onSubtractTodayUsage,
                    )
                }
                item {
                    SettingsCard(
                        settings = state.settings,
                        onOpenSettings = { showSettingsDialog = true },
                        onOpenPrivacyPolicy = { showPrivacyPolicyDialog = true },
                    )
                }
                item {
                    CalendarCard(
                        displayedMonth = state.displayedMonth,
                        usageByDate = state.usageByDate,
                        currentSummary = state.cycleSummary,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onJumpToCurrentMonth = onJumpToCurrentMonth,
                        onDayClick = { date -> editingDateIso = date.toString() },
                    )
                }
            }
        }
    }

    if (showSettingsDialog) {
        SettingsDialog(
            initialSettings = state.settings,
            onDismiss = { showSettingsDialog = false },
            onSave = { resetDay, monthlyTickets ->
                onSaveSettings(resetDay, monthlyTickets)
                showSettingsDialog = false
            },
        )
    }

    if (showPrivacyPolicyDialog) {
        PrivacyPolicyDialog(
            onDismiss = { showPrivacyPolicyDialog = false },
        )
    }

    if (editingDate != null) {
        DailyUsageEditorSheet(
            date = editingDate,
            initialCount = state.usageByDate[editingDate] ?: 0,
            onDismiss = { editingDateIso = null },
            onSave = { count ->
                onSaveUsage(editingDate, count)
                editingDateIso = null
            },
        )
    }
}

@Composable
private fun SummaryCard(summary: CycleSummary) {
    ElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "현재 주기",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "${formatDateRange(summary.cycleStart, summary.cycleEnd)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "사용 ${summary.usedTickets}장 / 총 ${summary.totalTickets}장",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            LinearProgressIndicator(
                progress = { summary.fractionUsed },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricPill(
                    modifier = Modifier.weight(1f),
                    label = "남음",
                    value = "${summary.remainingTickets}장",
                )
                MetricPill(
                    modifier = Modifier.weight(1f),
                    label = if (summary.overusedTickets > 0) "초과" else "초과 없음",
                    value = if (summary.overusedTickets > 0) "${summary.overusedTickets}장" else "0장",
                    emphasized = summary.overusedTickets > 0,
                )
            }
        }
    }
}

@Composable
private fun TodayActionCard(
    todayCount: Int,
    onAddUsage: () -> Unit,
    onSubtractUsage: () -> Unit,
) {
    ElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "오늘 사용",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "${todayCount}장",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "아무 버튼도 누르지 않으면 오늘은 미사용으로 계산됩니다.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onAddUsage,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "사용 추가",
                        modifier = Modifier.size(28.dp),
                    )
                }
                FilledTonalButton(
                    onClick = onSubtractUsage,
                    enabled = todayCount > 0,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "사용 감소",
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    settings: AppSettings,
    onOpenSettings: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
) {
    ElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "기본 설정",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "매달 ${settings.resetDay}일에 식권을 초기화하고, 한 주기 식권은 ${settings.monthlyTickets}장으로 계산합니다.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "31일처럼 긴 날짜를 선택해도 짧은 달은 말일 기준으로 자동 보정됩니다.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "개인정보와 식권 사용 기록은 기기 내부에만 저장되며 외부 서버로 전송되지 않습니다.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "설정 변경")
            }
            OutlinedButton(
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "개인정보 처리방침")
            }
        }
    }
}

@Composable
private fun CalendarCard(
    displayedMonth: YearMonth,
    usageByDate: Map<LocalDate, Int>,
    currentSummary: CycleSummary,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToCurrentMonth: () -> Unit,
    onDayClick: (LocalDate) -> Unit,
) {
    val locale = Locale.KOREAN
    val calendarDays = remember(displayedMonth, locale) {
        buildCalendarDays(displayedMonth, locale)
    }

    ElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "사용 현황 캘린더",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(onClick = onJumpToCurrentMonth) {
                    Text(text = "이번 달")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(onClick = onPreviousMonth) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "이전 달",
                    )
                }
                Text(
                    text = formatMonth(displayedMonth),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalIconButton(onClick = onNextMonth) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "다음 달",
                    )
                }
            }
            WeekdayHeader(locale = locale)
            calendarDays.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    week.forEach { calendarDay ->
                        DayCell(
                            modifier = Modifier.weight(1f),
                            date = calendarDay.date,
                            inDisplayedMonth = calendarDay.inDisplayedMonth,
                            usageCount = usageByDate[calendarDay.date] ?: 0,
                            isInCurrentCycle = !calendarDay.date.isBefore(currentSummary.cycleStart) &&
                                !calendarDay.date.isAfter(currentSummary.cycleEnd),
                            onClick = { onDayClick(calendarDay.date) },
                        )
                    }
                }
            }
            Text(
                text = "날짜를 누르면 해당 일자의 식권 사용 수를 수정할 수 있습니다.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WeekdayHeader(locale: Locale) {
    val firstDayOfWeek = WeekFields.of(locale).firstDayOfWeek
    val orderedDays = List(7) { offset ->
        firstDayOfWeek.plus(offset.toLong())
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        orderedDays.forEach { dayOfWeek ->
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = dayOfWeek.getDisplayName(TextStyle.NARROW_STANDALONE, locale),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DayCell(
    modifier: Modifier = Modifier,
    date: LocalDate,
    inDisplayedMonth: Boolean,
    usageCount: Int,
    isInCurrentCycle: Boolean,
    onClick: () -> Unit,
) {
    val isToday = date == LocalDate.now()
    val cellShape = RoundedCornerShape(12.dp)
    val backgroundColor = when {
        isToday -> MaterialTheme.colorScheme.primaryContainer
        isInCurrentCycle -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }
    val borderColor = if (isToday) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }

    Surface(
        modifier = modifier
            .aspectRatio(0.86f)
            .alpha(if (inDisplayedMonth) 1f else 0.38f)
            .border(width = 1.dp, color = borderColor, shape = cellShape)
            .clickable(onClick = onClick),
        shape = cellShape,
        color = backgroundColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (usageCount > 0) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Text(
                            text = "${usageCount}회 사용",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                lineHeight = 9.sp,
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Clip,
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DailyUsageEditorSheet(
    date: LocalDate,
    initialCount: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var countText by rememberSaveable(date.toString()) { mutableStateOf(initialCount.toString()) }
    val count = countText.toIntOrNull()?.coerceIn(0, 999) ?: 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = formatFullDate(date),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "하루에 여러 장 사용할 수 있습니다. 0으로 저장하면 미사용 처리됩니다.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = countText,
                onValueChange = { input ->
                    if (input.all(Char::isDigit) && input.length <= 3) {
                        countText = input
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(text = "사용 장수") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        countText = (count - 1).coerceAtLeast(0).toString()
                    },
                    enabled = count > 0,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "1장 줄이기")
                }
                FilledTonalButton(
                    onClick = {
                        countText = (count + 1).coerceAtMost(999).toString()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "1장 추가")
                }
            }
            Button(
                onClick = { onSave(count) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "저장")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsDialog(
    initialSettings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit,
) {
    var resetDayText by rememberSaveable { mutableStateOf(initialSettings.resetDay.toString()) }
    var monthlyTicketsText by rememberSaveable { mutableStateOf(initialSettings.monthlyTickets.toString()) }

    val resetDay = resetDayText.toIntOrNull()?.coerceIn(1, 31)
    val monthlyTickets = monthlyTicketsText.toIntOrNull()?.coerceIn(1, 999)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "기본값 설정") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = resetDayText,
                    onValueChange = { input ->
                        if (input.all(Char::isDigit) && input.length <= 2) {
                            resetDayText = input
                        }
                    },
                    label = { Text(text = "매달 초기화 날짜") },
                    supportingText = { Text(text = "1일부터 31일까지 입력하세요.") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(
                    value = monthlyTicketsText,
                    onValueChange = { input ->
                        if (input.all(Char::isDigit) && input.length <= 3) {
                            monthlyTicketsText = input
                        }
                    },
                    label = { Text(text = "한 주기 식권 수") },
                    supportingText = { Text(text = "1장 이상 입력하세요.") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                Text(
                    text = "예: 20일, 25장으로 설정하면 매달 20일부터 다음 달 19일까지 25장을 계산합니다.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(resetDay ?: initialSettings.resetDay, monthlyTickets ?: initialSettings.monthlyTickets)
                },
                enabled = resetDay != null && monthlyTickets != null,
            ) {
                Text(text = "저장")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "취소")
            }
        },
    )
}

@Composable
private fun PrivacyPolicyDialog(
    onDismiss: () -> Unit,
) {
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "개인정보 처리방침") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "식권 캘린더는 로그인 없이 사용할 수 있으며, 식권 사용 기록과 기본 설정을 사용자의 기기 내부 저장소에만 보관합니다.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "앱은 이름, 이메일, 연락처, 위치, 결제 정보 같은 개인정보를 수집하거나 외부 서버로 전송하지 않습니다.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "홈 화면 위젯은 앱에 저장된 동일한 로컬 데이터를 읽어 오늘 사용량과 남은 식권을 표시합니다.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "광고 SDK, 분석 SDK, 계정 연동 기능은 포함되어 있지 않습니다. 앱 기능이나 수집 항목이 바뀌면 이 방침도 함께 업데이트됩니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "닫기")
            }
        },
    )
}

@Composable
private fun MetricPill(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    emphasized: Boolean = false,
) {
    val backgroundColor = if (emphasized) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (emphasized) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        color = backgroundColor,
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private data class CalendarDay(
    val date: LocalDate,
    val inDisplayedMonth: Boolean,
)

private fun buildCalendarDays(
    month: YearMonth,
    locale: Locale,
): List<CalendarDay> {
    val firstDayOfWeek = WeekFields.of(locale).firstDayOfWeek
    val firstOfMonth = month.atDay(1)
    val leadingOffset = (7 + firstOfMonth.dayOfWeek.value - firstDayOfWeek.value) % 7
    val firstVisibleDate = firstOfMonth.minusDays(leadingOffset.toLong())

    return List(42) { index ->
        val date = firstVisibleDate.plusDays(index.toLong())
        CalendarDay(
            date = date,
            inDisplayedMonth = YearMonth.from(date) == month,
        )
    }
}

private fun formatMonth(month: YearMonth): String {
    return month.format(DateTimeFormatter.ofPattern("yyyy년 M월", Locale.KOREAN))
}

private fun formatDateRange(start: LocalDate, end: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd", Locale.KOREAN)
    return "${start.format(formatter)} - ${end.format(formatter)}"
}

private fun formatFullDate(date: LocalDate): String {
    return date.format(DateTimeFormatter.ofPattern("yyyy년 M월 d일", Locale.KOREAN))
}
