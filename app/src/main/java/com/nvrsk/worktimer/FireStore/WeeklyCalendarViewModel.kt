package com.nvrsk.worktimer.firestore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

class WeeklyCalendarViewModel(val firestoreRepository: FirestoreRepository) : ViewModel() {

    val workSheets = firestoreRepository.workSheets

    private val _weeks = MutableStateFlow(listOf<LocalDate>())
    val weeks = _weeks.asStateFlow()

    fun scrollLeft(targetWeek: LocalDate) {
        val index = _weeks.value.indexOf(targetWeek)
        if (_weeks.value.getOrNull(index - 4) != null) return

        val monday = targetWeek.plusWeeks(-4)
        firestoreRepository.loadWorkSheets(monday, monday.plusDays(6))
    }

    fun scrollRight(targetWeek: LocalDate) {
        val index = _weeks.value.indexOf(targetWeek)
        if (_weeks.value.getOrNull(index + 4) != null) return

        val monday = targetWeek.plusWeeks(4)
        firestoreRepository.loadWorkSheets(monday, monday.plusDays(6))
    }

    fun scrollToWeek(targetWeek: LocalDate) {
        val monday = targetWeek.with(DayOfWeek.MONDAY).plusWeeks(-4)
        val sunday = monday.plusDays(6).plusWeeks(4)
        val mondays = buildDaysList(monday, sunday).filter { it.dayOfWeek == DayOfWeek.MONDAY }

        for (week in mondays) {
            if (_weeks.value.contains(week)) continue
            firestoreRepository.loadWorkSheets(week, week.plusDays(6))
        }
    }

    init {
        viewModelScope.launch {
            firestoreRepository.loadedDays.collect { days ->
                _weeks.value =
                    (_weeks.value + days.filter { it.dayOfWeek == DayOfWeek.MONDAY }.filter {
                        (0..6).all { offset ->
                            days.contains(it.plusDays(offset.toLong()))
                        }
                    }).distinct().sorted()
            }
        }
    }

}