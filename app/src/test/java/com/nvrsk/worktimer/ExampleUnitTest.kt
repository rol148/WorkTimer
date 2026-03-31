package com.nvrsk.worktimer

import android.util.Log
import com.nvrsk.worktimer.utils.WorkSheet
import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun Hui(){
        val workSheet = WorkSheet().fromJson("{\"breakPeriods\":[{\"end\":\"14:49:04\",\"start\":\"14:48:51\"}],\"isFirstPeriodSet\":true,\"sheetName\":\"privet\",\"workPeriods\":[{\"end\":\"14:48:51\",\"start\":\"14:48:07\"},{\"end\":\"14:49:21\",\"start\":\"14:49:04\"}]}")
        println(workSheet.getPeriods().toString())
    }
}