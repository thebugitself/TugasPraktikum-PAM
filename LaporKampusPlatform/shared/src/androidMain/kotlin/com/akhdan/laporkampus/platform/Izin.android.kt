package com.akhdan.laporkampus.platform

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

fun bukaPengaturan(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

@Composable
actual fun rememberBukaPengaturan(): () -> Unit {
    val ctx = LocalContext.current
    return { bukaPengaturan(ctx) }
}

@Composable
actual fun rememberIzinNotifikasi(hasil: (Boolean) -> Unit): () -> Unit {
    val ctx = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasil(it) }
    return {
        if (Build.VERSION.SDK_INT < 33) hasil(NotificationManagerCompat.from(ctx).areNotificationsEnabled())
        else if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) hasil(true)
        else launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

@Composable
actual fun izinKameraDiberikan(refresh: Int): Boolean {
    val ctx = LocalContext.current
    // refresh dibaca supaya hasil dihitung ulang saat tombol Cek ulang ditekan
    return refresh >= 0 && ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
}

@Composable
actual fun rememberGetar(): () -> Unit {
    val ctx = LocalContext.current
    return {
        val v = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (v != null) {
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
            else @Suppress("DEPRECATION") v.vibrate(200)
        }
        println("LaporKampus: getar dipanggil")
    }
}
