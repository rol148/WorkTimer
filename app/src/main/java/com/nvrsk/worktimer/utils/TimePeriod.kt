package com.nvrsk.worktimer.utils

import java.time.LocalTime

data class TimePeriod(
    val start: LocalTime = LocalTime.of(0, 0, 0),
    val end: LocalTime = LocalTime.of(0, 0, 0),
) {
    init {
        require(!start.isAfter(end)) { "Start time must be before end time" }
    }
}