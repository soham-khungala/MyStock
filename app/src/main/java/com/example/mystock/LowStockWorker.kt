package com.example.mystock

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class LowStockWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val sessionManager = SessionManager(applicationContext)
        
        // Only run if notifications are enabled by user
        if (sessionManager.isNotificationsEnabled()) {
            val db = AppDatabase.getDatabase(applicationContext)
            val lowStockProducts = db.productDao().getLowStockProductsSync()

            if (lowStockProducts.isNotEmpty()) {
                val notificationHelper = NotificationHelper(applicationContext)
                
                // For simplicity, notify about the first low stock product found
                val topProduct = lowStockProducts[0]
                notificationHelper.showLowStockNotification(topProduct.name, topProduct.quantity)
            }
        }
        
        return Result.success()
    }
}