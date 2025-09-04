package com.nvrsk.worktimer

import android.app.Service
import android.content.Intent
import android.os.IBinder

class StorageService(): Service() {



    override fun onBind(p0: Intent?): IBinder? {
        return null
    }
}