package com.nvrsk.worktimer.utils

import java.time.LocalTime

data class TimePeriod(val start: LocalTime, val end: LocalTime) {
    init {
        require(!start.isAfter(end)) { "Start time must be before end time" }
    }
}

class WorkSheet {
    private val workPeriods = mutableListOf<TimePeriod>()
    private val breakPeriods = mutableListOf<TimePeriod>()

    fun addWorkPeriod(start: LocalTime, end: LocalTime) {
        workPeriods.add(TimePeriod(start, end))
    }

    fun addBreakPeriod(start: LocalTime, end: LocalTime) {
        breakPeriods.add(TimePeriod(start, end))
    }

    fun getOverallStart(): LocalTime {
        if (workPeriods.isEmpty()) {
            throw IllegalStateException("No work periods defined")
        }
        return workPeriods.minByOrNull { it.start }?.start
            ?: throw IllegalStateException("No work periods defined")
    }

    fun getOverallEnd(): LocalTime {
        if (workPeriods.isEmpty()) {
            throw IllegalStateException("No work periods defined")
        }
        return workPeriods.maxByOrNull { it.end }?.end
            ?: throw IllegalStateException("No work periods defined")
    }

    fun getWorkPeriods(): List<TimePeriod> = workPeriods
    fun getBreakPeriods(): List<TimePeriod> = breakPeriods

    override fun toString(): String {
        return "WorkSchedule(workPeriods=$workPeriods, breakPeriods=$breakPeriods)"
    }
}