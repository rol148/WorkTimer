package com.nvrsk.worktimer.application

import android.app.Application
import com.nvrsk.worktimer.StorageRepository
import com.nvrsk.worktimer.TimerRepository

class WorkTimerApp: Application() {

    val dataShareRepository: TimerRepository by lazy {
        TimerRepository(this)
    }

    val storageRepository: StorageRepository by lazy {
        StorageRepository(this)
    }


}