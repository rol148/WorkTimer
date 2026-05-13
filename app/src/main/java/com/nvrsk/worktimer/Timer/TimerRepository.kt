package com.nvrsk.worktimer.Timer

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.mutableStateOf
import com.nvrsk.worktimer.utils.TimePeriod
import com.nvrsk.worktimer.utils.WorkSheet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalTime

@Suppress("UNREACHABLE_CODE")
class TimerRepository(private val context: Context) {

    var workTime = mutableStateOf(LocalTime.of(0, 0, 0))
    private val _destroyValue = MutableStateFlow(TimePeriod())
    private val destroyValue = _destroyValue.asStateFlow()
    private var isFirstPeriodSet = false
    private var workSheet = WorkSheet()

    private val intent = Intent(context, TimerService::class.java).apply {
        putExtra("startData", "Privet")
    }
    var isServiceActive = mutableStateOf(false)


    init {
        observeDestroyValue()
    }


    private fun observeDestroyValue() {
        CoroutineScope(Dispatchers.Default).launch {
            _destroyValue.collect{ newValue ->
                if (isFirstPeriodSet) {
                    workSheet.addWorkPeriod(newValue)
                }
            }
        }
    }

    fun extractWorkSheet(workSheetTitle: String): WorkSheet {
        workSheet.setSheetTitle(workSheetTitle)
        val _sheet = workSheet
        destroyWorkSheet()
        return _sheet
    }

    fun updateDestroyValue(value: TimePeriod) {
        isFirstPeriodSet = true
        _destroyValue.value = value
    }

    fun destroyWorkSheet() {
        workTime.value = LocalTime.of(0, 0, 0)
        workSheet = WorkSheet()
        isFirstPeriodSet = false
    }

    private fun startService() {
        context.startForegroundService(intent)
    }

    private fun destroyService() {
        context.stopService(intent)
    }

    fun toggleService() {
        if (!isServiceActive.value) startService() else destroyService()
        isServiceActive.value = !isServiceActive.value
    }

    /*fun getJsonWorkSheet(name: String): String {
        workSheet.setSheetName(name)
        return workSheet.toJson()
        workSheet = WorkSheet()
        isFirstPeriodSet = false
    }*/



}