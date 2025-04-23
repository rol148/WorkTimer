package com.nvrsk.worktimer

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class TimerViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TimerViewModel::class.java)) {
            return TimerViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class TimerViewModel(private val context: Context) : ViewModel() {

    private val intent = Intent(context, TimerService::class.java).apply {
        putExtra("startData", "Privet")
    }
    private var isServiceActive = false

    private fun startService() {

        context.startForegroundService(intent)
    }

    private fun destroyService() {
        context.stopService(intent)
    }

    fun toggleService() {
        if (!isServiceActive) startService() else destroyService()
        isServiceActive = !isServiceActive
    }
}