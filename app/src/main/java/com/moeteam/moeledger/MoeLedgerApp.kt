package com.moeteam.moeledger

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MoeLedgerApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        
        // 初始化 Firebase
        FirebaseApp.initializeApp(this)
        Firebase.crashlytics.setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG)
        
        // 创建通知渠道
        createNotificationChannels()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)
        
        // 备份通知渠道
        val backupChannel = NotificationChannel(
            CHANNEL_BACKUP,
            "备份提醒",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "数据备份相关通知"
        }
        
        // 借贷提醒渠道
        val debtChannel = NotificationChannel(
            CHANNEL_DEBT,
            "借贷提醒",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "借贷逾期提醒"
            enableVibration(true)
        }
        
        // 预算提醒渠道
        val budgetChannel = NotificationChannel(
            CHANNEL_BUDGET,
            "预算提醒",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "预算超支提醒"
        }
        
        manager.createNotificationChannel(backupChannel)
        manager.createNotificationChannel(debtChannel)
        manager.createNotificationChannel(budgetChannel)
    }

    companion object {
        const val CHANNEL_BACKUP = "backup"
        const val CHANNEL_DEBT = "debt"
        const val CHANNEL_BUDGET = "budget"
    }
}
