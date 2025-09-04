package com.nvrsk.worktimer.utils

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.time.LocalTime

val gson =
    GsonBuilder().registerTypeAdapter(LocalTime::class.java, LocalTimeGsonParser()).create()

class WorkSheet {
    private var isFirstPeriodSet = false
    private val workPeriods = mutableListOf<TimePeriod>()
    private val breakPeriods = mutableListOf<TimePeriod>()
    private var sheetName: String? = null

    fun setSheetName(name: String) {
        sheetName = name
    }

    fun getSheetName(): String {
        return sheetName?: throw IllegalStateException("Name not set")
    }


    private fun addWorkPeriod(start: LocalTime, end: LocalTime) {
        addWorkPeriod(TimePeriod(start, end))
    }

    fun addWorkPeriod(timePeriod: TimePeriod) {
        if (/* TODO (timePeriod.start >= workPeriods[workPeriods.size - 1].end)*/ true  ) {
            if (isFirstPeriodSet) {
                val breakPeriod = TimePeriod(
                    workPeriods[workPeriods.size - 1].end,
                    timePeriod.start
                )
                breakPeriods.add(breakPeriod)
            }
            workPeriods.add(timePeriod)
            isFirstPeriodSet = true
        } else {
            throw IllegalArgumentException("New work period overlaps with existing periods")
        }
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

    fun toJson(): String {

        return gson.toJson(this)
    }

    override fun toString(): String {
        return "WorkSheet(workPeriods=$workPeriods, breakPeriods=$breakPeriods)"
    }

    fun fromJson(json: String): WorkSheet {
        return gson.fromJson(json, WorkSheet::class.java)
    }
}