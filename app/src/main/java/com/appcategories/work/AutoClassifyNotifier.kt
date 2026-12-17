package com.appcategories.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.appcategories.MainActivity
import com.appcategories.R

/** 新安装应用自动归类后的通知（Android 13+ 需要 POST_NOTIFICATIONS 运行时权限）。 */
object AutoClassifyNotifier {

    const val CHANNEL_ID = "auto_classify"
    private const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "自动归类结果",
                        NotificationManager.IMPORTANCE_DEFAULT,
                    ).apply { description = "已为您的新安装应用自动完成分类" }
                )
            }
        }
    }

    fun notifyAutoClassified(context: Context, label: String, categoryName: String, packageName: String) {
        ensureChannel(context)
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("focus_package", packageName)
        }
        val pending = PendingIntent.getActivity(
            context,
            packageName.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("已自动归类")
            .setContentText("「$label」已归入「$categoryName」")
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            nm.notify(NOTIFICATION_ID, notification)
        } catch (t: Throwable) {
            // SecurityException：用户拒绝了通知权限，静默忽略——归类本身已经完成
        }
    }

    /** 新装应用未命中规则、进入「新应用·待确认」时提醒用户去确认。 */
    fun notifyNeedsConfirmation(context: Context, label: String, packageName: String) {
        ensureChannel(context)
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("focus_package", packageName)
        }
        val pending = PendingIntent.getActivity(
            context,
            (packageName + "_unsorted").hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("有新应用待确认")
            .setContentText("「$label」没有匹配到分类，已放入「新应用·待确认」")
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            nm.notify(NOTIFICATION_ID + 1, notification)
        } catch (t: Throwable) {
        }
    }
}
