package com.akhdan.laporkampus.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.akhdan.laporkampus.data.buatClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

// ---------------- Hands-on 1: Ktor client + GET ----------------

/** Hanya 3 properti, padahal server mengirim lebih banyak: ignoreUnknownKeys menyelamatkan. */
@Serializable
data class RemoteUser(val id: Int, val name: String, val email: String)

private val client = buatClient()

suspend fun fetchUsers(): List<RemoteUser> =
    client.get("https://jsonplaceholder.typicode.com/users").body()

@Composable
fun Handson1Screen(keluar: () -> Unit) {
    var hasil by remember { mutableStateOf("Belum dipanggil") }
    val scope = rememberCoroutineScope()
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = keluar) { Text("< Keluar latihan") }
        Text("Hands-on 1: GET /users")
        Button(onClick = {
            scope.launch {
                hasil = "Memuat..."
                hasil = try {
                    val users = fetchUsers()
                    println("fetchUsers: ${users.size} user, pertama = ${users.first()}")
                    "${users.size} user. Pertama: ${users.first()}"
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    "Gagal: ${e::class.simpleName}: ${e.message?.take(160)}"
                }
            }
        }) { Text("fetchUsers()") }
        Text(hasil)
    }
}

// ---------------- Hands-on 2: Repository + keadaan (tantangan: sealed interface) ----------------

class UserRepository {
    suspend fun getUsers(): List<RemoteUser> = fetchUsers()
}

sealed interface UiState {
    data object Loading : UiState
    data class Success(val users: List<RemoteUser>) : UiState
    data class Error(val message: String) : UiState
}

class UserListStateHolder(private val repository: UserRepository = UserRepository()) {
    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state.asStateFlow()

    suspend fun load() {
        _state.value = UiState.Loading
        _state.value = try {
            UiState.Success(repository.getUsers())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Terjadi kesalahan")
        }
    }
}

@Composable
fun Handson2Screen(keluar: () -> Unit) {
    val holder = remember { UserListStateHolder() }
    val state by holder.state.collectAsState()
    LaunchedEffect(Unit) { holder.load() }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = keluar) { Text("< Keluar latihan") }
        Text("Hands-on 2: keadaan = ${state::class.simpleName}")
        (state as? UiState.Success)?.let { Text("${it.users.size} user dimuat") }
        (state as? UiState.Error)?.let { Text(it.message, color = Color.Red) }
    }
}

// ---------------- Hands-on 3: UI daftar + coba lagi ----------------

@Composable
fun Handson3Screen(keluar: () -> Unit) {
    val holder = remember { UserListStateHolder() }
    val state by holder.state.collectAsState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { holder.load() }
    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = keluar, modifier = Modifier.padding(8.dp)) { Text("< Keluar latihan") }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (val s = state) {
                UiState.Loading -> CircularProgressIndicator()
                is UiState.Success -> LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(s.users, key = { it.id }) { u ->
                        Column {
                            Text(u.name)
                            Text(u.email, color = Color.Gray)
                        }
                    }
                }
                is UiState.Error -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.message, color = Color.Red)
                    Button(onClick = { scope.launch { holder.load() } }) { Text("Coba Lagi") }
                }
            }
        }
    }
}
