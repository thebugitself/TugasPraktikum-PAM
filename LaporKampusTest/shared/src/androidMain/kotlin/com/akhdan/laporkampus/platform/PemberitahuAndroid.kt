package com.akhdan.laporkampus.platform

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat

/** Context masuk lewat constructor, bukan object global. */
class PemberitahuAndroid(private val context: Context) : Pemberitahu {
    init {
        // Kanal dibuat sekali; membuat ulang dengan id sama tidak berbahaya.
        val kanal = NotificationChannelCompat.Builder("status", NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName("Status laporan").build()
        NotificationManagerCompat.from(context).createNotificationChannel(kanal)
    }

    @android.annotation.SuppressLint("MissingPermission") // izin dicek lewat areNotificationsEnabled()
    override fun tampilkan(judul: String, isi: String) {
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return
        val notif = NotificationCompat.Builder(context, "status")
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle(judul)
            .setContentText(isi)
            .setAutoCancel(true)
            .build()
        nm.notify(judul.hashCode(), notif)
    }
}
