package com.akhdan.laporkampus.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

private fun sudahIzin(ctx: Context) = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    .any { ContextCompat.checkSelfPermission(ctx, it) == PackageManager.PERMISSION_GRANTED }

@SuppressLint("MissingPermission") // izin sudah dicek di sudahIzin()
private fun ambil(ctx: Context, hasil: (HasilLokasi) -> Unit) {
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val aktif = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).filter { lm.isProviderEnabled(it) }
    val provider = aktif.firstOrNull()
    if (provider == null) { hasil(HasilLokasi.TidakTersedia); return }
    // Jalur cepat: lokasi terakhir yang diketahui.
    aktif.firstNotNullOfOrNull { lm.getLastKnownLocation(it) }?.let {
        hasil(HasilLokasi.Dapat(Koordinat(it.latitude, it.longitude))); return
    }
    fun selesai(lokasi: Location?) =
        hasil(lokasi?.let { HasilLokasi.Dapat(Koordinat(it.latitude, it.longitude)) } ?: HasilLokasi.TidakTersedia)
    if (Build.VERSION.SDK_INT >= 30) {
        lm.getCurrentLocation(provider, null, ContextCompat.getMainExecutor(ctx)) { selesai(it) }
    } else {
        @Suppress("DEPRECATION")
        lm.requestSingleUpdate(provider, object : LocationListener {
            override fun onLocationChanged(location: Location) = selesai(location)
            @Deprecated("Dibutuhkan di Android lama")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }, Looper.getMainLooper())
    }
}

@Composable
actual fun rememberAmbilLokasi(hasil: (HasilLokasi) -> Unit): () -> Unit {
    val ctx = LocalContext.current
    val minta = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { hasilIzin ->
        if (hasilIzin.values.any { it }) ambil(ctx, hasil) else hasil(HasilLokasi.IzinDitolak)
    }
    return {
        if (sudahIzin(ctx)) ambil(ctx, hasil)
        else minta.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
}
