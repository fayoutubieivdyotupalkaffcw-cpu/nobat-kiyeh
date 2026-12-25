package ir.nobatkiyeh.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class QueueNotificationService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var queueJob: kotlinx.coroutines.Job? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification(emptyList()))
        queueJob?.cancel()
        queueJob = serviceScope.launch {
            NobatDatabase.get(applicationContext).dao().observeQueue().collect { queue ->
                getSystemService(NotificationManager::class.java)
                    .notify(NOTIFICATION_ID, buildNotification(queue))
            }
        }
        return START_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "وضعیت صف نوبت", NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "نمایش مشتری فعلی، نفر بعدی و تعداد افراد منتظر"
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(queue: List<CustomerEntity>): Notification {
        val current = queue.firstOrNull { it.status == "SERVING" }
        val next = queue.firstOrNull { it.status == "WAITING" }
        val waiting = queue.count { it.status == "WAITING" }
        val currentLine = current?.let { "فعلی: ${it.displayNumber} - ${it.name}" } ?: "مشتری فعلی: —"
        val nextLine = next?.let { "نفر بعد: ${it.displayNumber} - ${it.name}" } ?: "نفر بعد: —"
        val content = "$currentLine\n$nextLine\nمنتظر: $waiting نفر"
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_today)
            .setContentTitle("نوبت کیه؟")
            .setContentText(currentLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        queueJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "queue_status"
        private const val NOTIFICATION_ID = 207

        fun start(context: Context) {
            val intent = Intent(context, QueueNotificationService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
