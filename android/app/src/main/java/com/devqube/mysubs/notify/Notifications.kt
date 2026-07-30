package com.devqube.mysubs.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.devqube.mysubs.MainActivity
import com.devqube.mysubs.R
import com.devqube.mysubs.widget.formatCount

object Notifications {

    private const val CHANNEL_NEW_SUB = "new_subscriber"
    private const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_NEW_SUB) != null) return
        val channel = NotificationChannel(
            CHANNEL_NEW_SUB,
            context.getString(R.string.notif_channel_new_sub_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notif_channel_new_sub_desc)
        }
        manager.createNotificationChannel(channel)
    }

    /**
     * Powiadomienie o nowym subskrybencie / nowych subskrybentach.
     * @param delta liczba nowych subskrybentów od ostatniego pomiaru
     * @param total aktualna łączna liczba
     */
    fun notifyNewSubscribers(context: Context, delta: Long, total: Long, channelTitle: String) {
        ensureChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return // brak zgody na powiadomienia — po cichu pomijamy
        }

        val title = if (delta == 1L) {
            "🎉 Nowy subskrybent!"
        } else {
            "🎉 +${formatCount(delta)} nowych subskrybentów!"
        }
        val who = channelTitle.ifBlank { "Twój kanał" }
        val text = "$who ma teraz ${formatCount(total)} subskrybentów"

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_NEW_SUB)
            .setSmallIcon(R.drawable.ic_youtube)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
