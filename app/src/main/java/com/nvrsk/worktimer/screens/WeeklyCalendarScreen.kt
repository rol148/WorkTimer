package com.nvrsk.worktimer.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nvrsk.worktimer.firestore.FirestoreRepository
import com.nvrsk.worktimer.firestore.WeeklyCalendarViewModel
import com.nvrsk.worktimer.ui.theme.WorkTimerTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ─── Data model ──────────────────────────────────────────────────────────────

/**
 * Рабочая задача, отображаемая в ячейке дня.
 *
 * [startSlot] / [endSlot] — индексы слота от 1 до 8 включительно,
 * где слот 1 = 08:00–10:00, слот 8 = 22:00–24:00.
 */
data class CalendarTask(
    val title: String,
    val startSlot: Int,
    val endSlot: Int,
    val duration: String = "",
    /** Задача продолжается на следующий день — не скруглять нижние углы */
    val continuesNextDay: Boolean = false,
    /** Задача продолжается с предыдущего дня — не скруглять верхние углы */
    val continuesFromPrevDay: Boolean = false,
)

// ─── Helpers ─────────────────────────────────────────────────────────────────

private fun DayOfWeek.toShortRussian(): String = when (this) {
    DayOfWeek.MONDAY -> "Пн"
    DayOfWeek.TUESDAY -> "Вт"
    DayOfWeek.WEDNESDAY -> "Ср"
    DayOfWeek.THURSDAY -> "Чт"
    DayOfWeek.FRIDAY -> "Пт"
    DayOfWeek.SATURDAY -> "Сб"
    DayOfWeek.SUNDAY -> "Вс"
}

/** Возвращает список дат Пн–Вс для недели, начинающейся с [monday]. */
private fun weekDays(monday: LocalDate): List<LocalDate> =
    (0..6).map { monday.plusDays(it.toLong()) }


@Composable
fun WeeklyCalendarRoute(
    firestoreRepository: FirestoreRepository,
    vm: WeeklyCalendarViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                WeeklyCalendarViewModel(firestoreRepository)
            }
        }
    )
) {
    val weeks by vm.weeks.collectAsState()
    WeeklyCalendarScreen(weeks)
}

@Composable
fun WeeklyCalendarScreen(weeks: List<LocalDate>) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 4)
    val currentWeekIndex by remember { derivedStateOf { listState.firstVisibleItemIndex } }
    val currentWeekStart = weeks.getOrNull(currentWeekIndex)

    val monthFormatter =
        remember { DateTimeFormatter.ofPattern("LLLL", Locale.forLanguageTag("ru")) }
    val yearFormatter = remember { DateTimeFormatter.ofPattern("yyyy") }
    val monthText =
        currentWeekStart?.format(monthFormatter)?.replaceFirstChar { it.uppercase() } ?: ""
    val yearText = currentWeekStart?.format(yearFormatter) ?: ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {


        LazyRow(
            state = listState,
            flingBehavior = rememberSnapFlingBehavior(listState),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            items(weeks.size) { index ->
                WeekGrid(
                    weekStart = weeks[index],
                    modifier = Modifier.fillParentMaxSize(),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = monthText,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = yearText,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}


@Composable
fun WeekGrid(
    weekStart: LocalDate,
    modifier: Modifier = Modifier,
    tasksByDay: Map<LocalDate, List<CalendarTask>> = emptyMap(),
) {
    val days = remember(weekStart) { weekDays(weekStart) }

    Column(modifier = modifier) {

        // Строка 1 — Пн, Вт, Ср
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            DayCell(
                days[0],
                isLeftColumn = true,
                tasks = tasksByDay[days[0]].orEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            VerticalDivider(color = MaterialTheme.colorScheme.primary)
            DayCell(
                days[1],
                isLeftColumn = false,
                tasks = tasksByDay[days[1]].orEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            VerticalDivider(color = MaterialTheme.colorScheme.primary)
            DayCell(
                days[2],
                isLeftColumn = false,
                tasks = tasksByDay[days[2]].orEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.primary)

        // Строка 2 — Чт, Пт, Сб
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            DayCell(
                days[3],
                isLeftColumn = true,
                tasks = tasksByDay[days[3]].orEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            VerticalDivider(color = MaterialTheme.colorScheme.primary)
            DayCell(
                days[4],
                isLeftColumn = false,
                tasks = tasksByDay[days[4]].orEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            VerticalDivider(color = MaterialTheme.colorScheme.primary)
            DayCell(
                days[5],
                isLeftColumn = false,
                tasks = tasksByDay[days[5]].orEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.primary)

        // Строка 3 — Вс + Статистика (weight(2f) = 2 столбца)
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            DayCell(
                days[6],
                isLeftColumn = true,
                tasks = tasksByDay[days[6]].orEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            VerticalDivider(color = MaterialTheme.colorScheme.primary)
            StatsCell(
                modifier = Modifier
                    .weight(2f)
                    .fillMaxHeight()
            )
        }
    }
}

@Suppress("UnusedBoxWithConstraintsScope")
@Composable
fun DayCell(
    day: LocalDate,
    isLeftColumn: Boolean,
    modifier: Modifier = Modifier,
    tasks: List<CalendarTask> = emptyList(),
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val isToday = day == LocalDate.now()

    Column(
        modifier = if (isToday)
            modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
        else
            modifier
    ) {

        // ── Заголовок ─────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = day.dayOfWeek.toShortRussian(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isToday) primaryColor else onSurface,
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = day.dayOfMonth.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isToday) primaryColor else onSurfaceVar,
            )
        }

        HorizontalDivider()

        // ── Тело ──────────────────────────────────────────────────────────────
        val dashColor = outlineVariant.copy(alpha = 0.7f)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds(),
        ) {
            val slotH = maxHeight / 16
            // Ширина зоны временны́х меток ("10"/"12"/"14"....)
            val timeLabelWidth = 18.dp
            val timeLabelHalfHeight = 8.dp

            // Пунктирные разделители после слотов 2, 4, 6 (с отступом под метки времени в левых ячейках)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val startX = if (isLeftColumn) timeLabelWidth.toPx() else 0f
                val effect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                for (slot in intArrayOf(2, 4, 6, 8, 10, 12, 14)) {
                    val y = size.height / 16f * slot
                    drawLine(
                        color = dashColor,
                        start = Offset(startX, y),
                        end = Offset(size.width, y),
                        pathEffect = effect,
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }


            if (isLeftColumn) {
                listOf(
                    2 to "10",
                    4 to "12",
                    6 to "14",
                    8 to "16",
                    10 to "18",
                    12 to "20",
                    14 to "22"
                ).forEach { (slot, label) ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = outlineColor,
                        modifier = Modifier
                            .offset(y = slotH * slot - timeLabelHalfHeight)
                            .padding(start = 2.dp),
                    )
                }
            }


            tasks.forEach { task ->
                val start = task.startSlot.coerceIn(1, 16)
                val end = task.endSlot.coerceIn(start, 16)

                val taskShape = RoundedCornerShape(
                    topStart = if (task.continuesFromPrevDay) 0.dp else 4.dp,
                    topEnd = if (task.continuesFromPrevDay) 0.dp else 4.dp,
                    bottomStart = if (task.continuesNextDay) 0.dp else 4.dp,
                    bottomEnd = if (task.continuesNextDay) 0.dp else 4.dp,
                )

                Box(
                    modifier = Modifier
                        .padding(start = 1.dp, end = 1.dp)
                        .offset(y = slotH * (start - 1))
                        .height(slotH * (end - start + 1))
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF488A46), taskShape)
                        .clip(taskShape)
                        .background(Color(0xFF4CAF50).copy(alpha = 0.5f)),
                ) {
                    Column {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Black,
                            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Text(
                            text = task.duration,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                            ),
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 2.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun StatsCell(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Итоги недели",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Часов: —",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "Задач: —",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WeeklyCalendarScreenPreview() {
    val thisMonday = LocalDate.now().with(DayOfWeek.MONDAY)
    val weeks: List<LocalDate> = remember {
        ((-4)..4).map { offset ->
            thisMonday.plusWeeks(offset.toLong())
        }
    }

    WorkTimerTheme {
        WeeklyCalendarScreen(weeks)
    }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
private fun WeekGridPreview() {
    WorkTimerTheme {
        val monday = LocalDate.of(2026, 4, 6)
        val tasks = mapOf(
            monday to listOf(
                CalendarTask("Разработка", 1, 3, "3ч 15м"),
                CalendarTask("Созвон", 5, 5, "45м"),
                // Задача через полночь — на этом дне идёт до конца (слот 16), нижние углы срезаны
                CalendarTask("Ночная задача", 14, 16, "2ч 00м", continuesNextDay = true),
            ),
            monday.plusDays(1) to listOf(
                // Продолжение ночной задачи — верхние углы срезаны
                CalendarTask("Ночная задача", 1, 2, "1ч 00м", continuesFromPrevDay = true),
            ),
            monday.plusDays(2) to listOf(
                CalendarTask("Ревью кода", 2, 4, "2ч 00м"),
            ),
            monday.plusDays(6) to listOf(
                CalendarTask("Планирование", 1, 2, "1ч 30м"),
            ),
        )
        WeekGrid(
            weekStart = monday,
            tasksByDay = tasks,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
