package com.moeteam.moeledger.debt.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.moeteam.moeledger.debt.R
import com.moeteam.moeledger.debt.domain.model.Debt
import com.moeteam.moeledger.debt.domain.model.DebtType
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

// ==========================================
// 通知渠道
// ==========================================

object NotificationChannels {
    const val DEBT_OVERDUE = "debt_overdue"
    const val DEBT_DUE_SOON = "debt_due_soon"
    const val DEBT_REMINDER = "debt_reminder"
}

// ==========================================
// 通知管理器
// ==========================================

@Singleton
class DebtNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val notificationManager = context.getSystemService(NotificationManager::class.java)
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    NotificationChannels.DEBT_OVERDUE,
                    "逾期提醒",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "借贷逾期提醒通知"
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 250, 250, 250)
                },
                NotificationChannel(
                    NotificationChannels.DEBT_DUE_SOON,
                    "即将到期",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "借贷即将到期提醒"
                },
                NotificationChannel(
                    NotificationChannels.DEBT_REMINDER,
                    "还款提醒",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "还款日提醒"
                }
            )
            
            notificationManager.createNotificationChannels(channels)
        }
    }
    
    // ==========================================
    // 逾期通知
    // ==========================================
    
    fun showOverdueNotification(debts: List<Debt>) {
        if (debts.isEmpty()) return
        
        val receivables = debts.filter { it.type == DebtType.RECEIVABLE }
        val payables = debts.filter { it.type == DebtType.PAYABLE }
        
        val title: String
        val content: String
        
        when {
            receivables.isNotEmpty() && payables.isNotEmpty() -> {
                title = "您有${debts.size}笔逾期借贷"
                content = "其中${receivables.size}笔别人欠您，${payables.size}笔您欠别人"
            }
            receivables.isNotEmpty() -> {
                title = "您有${receivables.size}笔待收款"
                content = "总计 ¥${receivables.sumOf { it.remainingAmount }}"
            }
            else -> {
                title = "您有${payables.size}笔待还款"
                content = "总计 ¥${payables.sumOf { it.remainingAmount }}"
            }
        }
        
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, NotificationChannels.DEBT_OVERDUE)
            .setSmallIcon(R.drawable.ic_notification_debt)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setGroup("debt_group")
            .build()
        
        try {
            NotificationManagerCompat.from(context).notify(OVERDUE_NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // 没有通知权限
        }
    }
    
    // ==========================================
    // 单笔逾期通知
    // ==========================================
    
    fun showSingleOverdueNotification(debt: Debt) {
        val type = if (debt.type == DebtType.RECEIVABLE) "别人欠您" else "您欠别人"
        val overdueDays = debt.getOverdueDays()
        
        val title = "借贷已逾期${overdueDays}天"
        val content = "${type} ¥${debt.remainingAmount}（${debt.counterparty}）"
        
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context,
            debt.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, NotificationChannels.DEBT_OVERDUE)
            .setSmallIcon(R.drawable.ic_notification_debt)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        try {
            NotificationManagerCompat.from(context)
                .notify(debt.id.hashCode(), notification)
        } catch (e: SecurityException) {
            // 没有通知权限
        }
    }
    
    // ==========================================
    // 即将到期通知
    // ==========================================
    
    fun showDueSoonNotification(debts: List<Debt>) {
        if (debts.isEmpty()) return
        
        val title = "您有${debts.size}笔借贷即将到期"
        val content = debts.joinToString("\n") { debt ->
            val days = debt.getRemainingDays()
            val type = if (debt.type == DebtType.RECEIVABLE) "收款" : "还款"
            "· ${debt.counterparty} - ¥${debt.remainingAmount}（${days}天后${type}）"
        }
        
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, NotificationChannels.DEBT_DUE_SOON)
            .setSmallIcon(R.drawable.ic_notification_debt)
            .setContentTitle(title)
            .setContentText("点击查看详细信息")
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setGroup("debt_group")
            .build()
        
        try {
            NotificationManagerCompat.from(context).notify(DUE_SOON_NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // 没有通知权限
        }
    }
    
    // ==========================================
    // 还款成功通知
    // ==========================================
    
    fun showRepaymentSuccessNotification(debt: Debt, repaymentAmount: BigDecimal) {
        val type = if (debt.type == DebtType.RECEIVABLE) "收款" : "还款"
        val title = "${type}成功"
        val content = "已${type} ¥$repaymentAmount 给 ${debt.counterparty}"
        
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context,
            debt.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, NotificationChannels.DEBT_REMINDER)
            .setSmallIcon(R.drawable.ic_notification_debt)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        try {
            NotificationManagerCompat.from(context)
                .notify(debt.id.hashCode(), notification)
        } catch (e: SecurityException) {
            // 没有通知权限
        }
    }
    
    // ==========================================
    // 取消通知
    // ==========================================
    
    fun cancelNotification(notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
    
    fun cancelAllNotifications() {
        NotificationManagerCompat.from(context).cancelAll()
    }
    
    companion object {
        private const val OVERDUE_NOTIFICATION_ID = 1001
        private const val DUE_SOON_NOTIFICATION_ID = 1002
    }
}

// ==========================================
// 通知调度器
// ==========================================

@Singleton
class DebtNotificationScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notificationManager: DebtNotificationManager,
    private val debtRepository: com.moeteam.moeledger.debt.domain.repository.DebtRepository
) {
    private val workManager = androidx.work.WorkManager.getInstance(context)
    
    /**
     * 调度每日检查
     */
    fun scheduleDailyCheck() {
        val workRequest = androidx.work.PeriodicWorkRequestBuilder<DailyDebtCheckWorker>(
            1, java.util.concurrent.TimeUnit.DAYS
        )
            .setInitialDelay(1, java.util.concurrent.TimeUnit.HOURS)
            .build()
        
        workManager.enqueueUniquePeriodicWork(
            "daily_debt_check",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
    
    /**
     * 立即执行检查
     */
    suspend fun checkNow() {
        checkOverdueDebts()
        checkUpcomingDebts()
    }
    
    private suspend fun checkOverdueDebts() {
        when (val result = debtRepository.getUpcomingReminders(0)) {
            is com.moeteam.moeledger.common.result.MoeResult.Success -> {
                val overdueDebts = result.data.filter { it.isOverdue() }
                if (overdueDebts.isNotEmpty()) {
                    notificationManager.showOverdueNotification(overdueDebts)
                }
            }
            is com.moeteam.moeledger.common.result.MoeResult.Error -> {
                // 忽略错误
            }
        }
    }
    
    private suspend fun checkUpcomingDebts() {
        when (val result = debtRepository.getUpcomingReminders(7)) {
            is com.moeteam.moeledger.common.result.MoeResult.Success -> {
                val upcomingDebts = result.data.filter { !it.isOverdue() && it.getRemainingDays() <= 7 }
                if (upcomingDebts.isNotEmpty()) {
                    notificationManager.showDueSoonNotification(upcomingDebts)
                }
            }
            is com.moeteam.moeledger.common.result.MoeResult.Error -> {
                // 忽略错误
            }
        }
    }
}

// ==========================================
// Worker
// ==========================================

class DailyDebtCheckWorker(
    context: android.content.Context,
    params: androidx.work.WorkerParameters
) : androidx.work.CoroutineWorker(context, params) {
    
    @javax.inject.Inject
    lateinit var notificationScheduler: DebtNotificationScheduler
    
    override suspend fun doWork(): Result {
        return try {
            notificationScheduler.checkNow()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
