package com.nvrsk.worktimer.utils

import android.util.Log
import com.google.gson.GsonBuilder
import java.time.LocalDateTime
import java.time.LocalTime

/*val gson = GsonBuilder()
    .registerTypeAdapter(LocalTime::class.java, LocalTimeGsonParser())
    .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeGsonParser())
    .create()*/

class WorkSheet {
    private var isFirstPeriodSet = false
    private val workPeriods = mutableListOf<TimePeriod>()
    private val breakPeriods = mutableListOf<TimePeriod>()
    private var sheetTitle: String = "untitled"
    private var startDate: LocalDateTime? = null

    fun setSheetTitle(name: String) {
        if (name.isBlank()) {
            throw IllegalArgumentException("Sheet title cannot be empty or blank")
        } else sheetTitle = name
    }

    fun getSheetTitle(): String = sheetTitle


    fun addWorkPeriod(timePeriod: TimePeriod) {
        if (/* TODO (timePeriod.start >= workPeriods[workPeriods.size - 1].end)*/ true  ) {
            if (isFirstPeriodSet) {
                val breakPeriod = TimePeriod(
                    workPeriods[workPeriods.size - 1].end,
                    timePeriod.start
                )
                breakPeriods.add(breakPeriod)
            } else {
                startDate = timePeriod.start
            }
            workPeriods.add(timePeriod)
            isFirstPeriodSet = true
        } else {
            throw IllegalArgumentException("New work period overlaps with existing periods")
        }
    }

    fun getStartDate(): LocalDateTime =
        startDate ?: throw IllegalStateException("No work periods defined")


    fun getOverallStart(): LocalDateTime {
        if (workPeriods.isEmpty()) {
            throw IllegalStateException("No work periods defined")
        }
        return workPeriods.minByOrNull { it.start }?.start
            ?: throw IllegalStateException("No work periods defined")
    }

    fun getOverallEnd(): LocalDateTime {
        if (workPeriods.isEmpty()) {
            throw IllegalStateException("No work periods defined")
        }
        return workPeriods.maxByOrNull { it.end }?.end
            ?: throw IllegalStateException("No work periods defined")
    }

    fun getWorkPeriods(): List<TimePeriod> = workPeriods
    fun getBreakPeriods(): List<TimePeriod> = breakPeriods
    fun getPeriods(): List<TimePeriod>{
        val allPeriods = mutableListOf<TimePeriod>()
        allPeriods.addAll(workPeriods)
        allPeriods.addAll(breakPeriods)
        return allPeriods.sortedBy { it.start }
    }

/*    fun setWorkPeriods(newList: List<TimePeriod>) {
        //only for Gson deserialization
        workPeriods.clear()
        workPeriods.addAll(newList)
    }*/


/*    fun setBreakPeriods(newList: List<TimePeriod>) {
        //only for Gson deserialization
        breakPeriods.clear()
        breakPeriods.addAll(newList)
    }*/
/*
    fun toJson(): String {

        return gson.toJson(this)
    }*/

    override fun toString(): String {
        return "WorkSheet(sheetTitle=$sheetTitle workPeriods=$workPeriods, breakPeriods=$breakPeriods)"
    }

   /* fun fromJson(json: String): WorkSheet {
        return gson.fromJson(json, WorkSheet::class.java)
    }*/
}