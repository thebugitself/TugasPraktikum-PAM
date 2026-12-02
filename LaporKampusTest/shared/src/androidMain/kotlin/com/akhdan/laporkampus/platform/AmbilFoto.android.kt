package com.akhdan.laporkampus.platform

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream

@Composable
actual fun rememberAmbilFoto(hasil: (HasilFoto) -> Unit): () -> Unit {
    val ctx = LocalContext.current
    val kamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        hasil(
            if (bitmap == null) HasilFoto.Dibatalkan
            else HasilFoto.Berhasil(ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }.toByteArray())
        )
    }
    val izin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh ->
        if (boleh) kamera.launch(null) else hasil(HasilFoto.IzinDitolak)
    }
    return {
        // Izin diminta tepat saat tombol ditekan. Tanpa izin, membuka kamera gagal (SecurityException).
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) kamera.launch(null)
        else izin.launch(Manifest.permission.CAMERA)
    }
}
