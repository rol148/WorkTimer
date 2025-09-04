package com.nvrsk.worktimer

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.nvrsk.worktimer.application.WorkTimerApp
import com.nvrsk.worktimer.utils.TimePeriod
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime

class TimerService() : Service() {

    private val channelId = "TIMER_CHANNEL"
    private var currentTime = mutableStateOf(LocalTime.now())
    private var workTime: MutableState<LocalTime> = mutableStateOf(LocalTime.of(0, 0, 0))
    private lateinit var repository: TimerRepository
    private val serviceScope = CoroutineScope(Dispatchers.Default)
    private lateinit var timeStart: LocalTime
    private lateinit var timeEnd: LocalTime

    @SuppressLint("ObsoleteSdkInt")
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Create the NotificationChannel.
            val name = "Timer Channel"
            val descriptionText = "Channel description"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val mChannel = NotificationChannel(channelId, name, importance)
            mChannel.description = descriptionText
            // Register the channel with the system. You can't change the importance
            // or other notification behaviors after this.
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(mChannel)
        }
    }


    private suspend fun timer() {
        while (true) {
            val now = LocalTime.now().withNano(0)
            if (currentTime.value != now) {
                currentTime.value = now
                workTime.value = workTime.value.plusSeconds(1)
            }
            delay(80)
        }
    }


    override fun onCreate() {
        super.onCreate()


        timeStart = LocalTime.now()

        createNotificationChannel()

        Log.d("Service", "Create ")

        repository = (application as WorkTimerApp).dataShareRepository

        workTime.value = repository.workTime.value

        repository.workTime = workTime

        serviceScope.launch {
            timer()
        }
    }


    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    @SuppressLint("ForegroundServiceType")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        val startData = intent?.getStringExtra("startData")

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Title")
            .setContentText("Text")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        ServiceCompat.startForeground(this, 228, notification, FOREGROUND_SERVICE_TYPE_SPECIAL_USE)

        Log.d("Service", "Command $startData")



        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()

        timeEnd = LocalTime.now()
        repository.updateDestroyValue(TimePeriod(timeStart, timeEnd))

        serviceScope.cancel()
        Log.d("Service", "Destroy")
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

}