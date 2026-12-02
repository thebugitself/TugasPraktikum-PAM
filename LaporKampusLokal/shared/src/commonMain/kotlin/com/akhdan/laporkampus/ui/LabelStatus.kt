package com.akhdan.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhdan.laporkampus.data.StatusLaporan

@Composable
fun LabelStatus(status: StatusLaporan, modifier: Modifier = Modifier) {
    val (teks, warna) = when (status) {
        StatusLaporan.Baru -> "Dikirim" to Color(0xFF1565C0)
        is StatusLaporan.Diproses -> "Diproses" to Color(0xFFEF6C00)
        is StatusLaporan.Selesai -> "Selesai" to Color(0xFF2E7D32)
    }
    Text(
        teks,
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .background(warna, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
