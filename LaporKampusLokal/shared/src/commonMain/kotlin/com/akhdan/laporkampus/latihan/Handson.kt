package com.akhdan.laporkampus.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.akhdan.laporkampus.db.Catatan
import com.akhdan.laporkampus.db.CatatanQueries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

/** Hands-on 2: repository catatan. getAll berupa Flow, tambah dan hapus cukup memanggil query. */
class CatatanRepository(private val q: CatatanQueries) {
    fun getAll(): Flow<List<Catatan>> = q.getAll().asFlow().mapToList(Dispatchers.Default)
    fun tambah(isi: String) = q.tambah(isi)
    fun hapus(id: Long) = q.hapus(id)
}

/** Hands-on 3: daftar catatan + form tambah + tombol hapus. Datanya bertahan setelah aplikasi ditutup. */
@Composable
fun CatatanScreen(repo: CatatanRepository, keluar: () -> Unit) {
    val catatan by repo.getAll().collectAsState(initial = emptyList())
    var isi by remember { mutableStateOf("") }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = keluar) { Text("< Keluar latihan") }
        Text("Catatan offline (${catatan.size})")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(isi, { isi = it }, label = { Text("Catatan baru") }, modifier = Modifier.weight(1f))
            Button(onClick = { if (isi.isNotBlank()) { repo.tambah(isi.trim()); isi = "" } }) { Text("Tambah") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(catatan, key = { it.id }) { c ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(c.isi, Modifier.weight(1f))
                    TextButton(onClick = { repo.hapus(c.id) }) { Text("Hapus") }
                }
            }
        }
    }
}
