package com.nvrsk.worktimer.application

import android.app.Application
import com.nvrsk.worktimer.StorageRepository
import com.nvrsk.worktimer.Timer.TimerRepository
import com.nvrsk.worktimer.auth.AuthRepository

class WorkTimerApp: Application() {

    val timerRepository: TimerRepository by lazy {
        TimerRepository(this)
    }

    val storageRepository: StorageRepository by lazy {
        StorageRepository(this)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(this)
    }


}