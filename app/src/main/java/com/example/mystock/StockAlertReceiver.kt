package com.example.mystock

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StockAlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val sessionManager = SessionManager(context)

        // Only run if user is logged in and notifications are enabled
        if (!sessionManager.isNotificationsEnabled() || !sessionManager.isLoggedIn()) {
            return
        }

        val userId = sessionManager.getUserId()
        val db = AppDatabase.getDatabase(context)

        // Use Coroutine to check DB and show notification
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val lowStockProducts = db.productDao().getLowStockProductsSync(userId)
                if (lowStockProducts.isNotEmpty()) {
                    val notificationHelper = NotificationHelper(context)
                    if (lowStockProducts.size == 1) {
                        val product = lowStockProducts[0]
                        notificationHelper.showLowStockNotification(product.name, product.quantity, product.id)
                    } else {
                        notificationHelper.showLowStockNotification("Multiple Items Low", lowStockProducts.size, 999)
                    }
                }
            } catch (e: Exception) {
                Log.e("StockAlertReceiver", "Error: ${e.message}")
            }

            // Reschedule the next alarm in 1 minute
            scheduleNextAlarm(context)
        }
    }

    companion object {
        fun scheduleNextAlarm(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, StockAlertReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context, 1002, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val triggerTime = System.currentTimeMillis() + 60000 // 1 minute from now

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // This wakes up the phone even in Doze Mode
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        }
    }
}