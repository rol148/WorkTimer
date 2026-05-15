package com.nvrsk.worktimer.application

import android.app.Application
import com.nvrsk.worktimer.timer.TimerRepository
import com.nvrsk.worktimer.auth.AuthRepository
import com.nvrsk.worktimer.firestore.FirestoreRepository

class WorkTimerApp: Application() {

    val timerRepository: TimerRepository by lazy {
        TimerRepository(this)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(this)
    }

}