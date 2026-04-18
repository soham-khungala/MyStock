package com.example.mystock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // When the phone restarts, automatically start the Low Stock check loop
            val workRequest = OneTimeWorkRequestBuilder<LowStockWorker>().build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "LowStockCheckChain",
                ExistingWorkPolicy.KEEP, // Don't restart if already running
                workRequest
            )
        }
    }
}