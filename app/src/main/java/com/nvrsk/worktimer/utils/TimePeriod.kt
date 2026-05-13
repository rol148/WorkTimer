package com.nvrsk.worktimer.utils

import java.time.LocalDateTime

data class TimePeriod(
    val start: LocalDateTime = LocalDateTime.now(),
    val end: LocalDateTime = LocalDateTime.now(),
) {
    init {
        require(!start.isAfter(end)) { "Start time must be before end time" }
    }
}