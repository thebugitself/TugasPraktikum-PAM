package com.akhdan.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhdan.laporkampus.nav.ModeTab

@Composable
fun LayarAsisten() {
    // rememberSaveable: isinya ikut disimpan saveState dan dipulihkan restoreState.
    var draf by rememberSaveable { mutableStateOf("") }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Asisten AI", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Diisi di Modul 9.", color = Color.Gray)
        OutlinedTextField(
            draf, { draf = it },
            label = { Text("Draf pertanyaan (uji restoreState)") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun LayarProfil(
    modeTab: ModeTab,
    gantiMode: (ModeTab) -> Unit,
    bukaDetail: (Int) -> Unit,
    bukaLatihan: (Int) -> Unit,
) {
    var ketukan by rememberSaveable { mutableIntStateOf(0) }
    Column(
        Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Profil", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Akhdan Arif, Teknik Informatika ITERA", color = Color.Gray)
        OutlinedButton(onClick = { ketukan++ }) { Text("Penghitung (uji restoreState): $ketukan") }

        HorizontalDivider()
        Text("Percobaan menu bawah", fontWeight = FontWeight.SemiBold)
        ModeTab.entries.forEach { m ->
            Row(
                Modifier.fillMaxWidth().selectable(selected = m == modeTab, onClick = { gantiMode(m) }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = m == modeTab, onClick = { gantiMode(m) })
                Text(m.label)
            }
        }

        HorizontalDivider()
        Text("Uji detail", fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = { bukaDetail(99) }) { Text("Buka detail id 99 (tidak ada)") }

        HorizontalDivider()
        Text("Hands-on P5", fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = { bukaLatihan(1) }) { Text("Latihan 1: NavHost dasar") }
        OutlinedButton(onClick = { bukaLatihan(2) }) { Text("Latihan 2: passing data (rute string)") }
        OutlinedButton(onClick = { bukaLatihan(22) }) { Text("Latihan 2 tantangan: rute bertipe + toRoute") }
        OutlinedButton(onClick = { bukaLatihan(3) }) { Text("Latihan 3: bottom navigation") }
    }
}
