package com.mireproductor.app

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val requestPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PlayerEngine.init(this)
        ContextCompat.startForegroundService(this, Intent(this, PlaybackService::class.java))

        val permissions = mutableListOf(Manifest.permission.POST_NOTIFICATIONS)
        if (Build.VERSION.SDK_INT >= 33) { 
            permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
            permissions.add(Manifest.permission.READ_MEDIA_VIDEO) 
        } else { 
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE) 
        }
        requestPermissions.launch(permissions.toTypedArray())

        controllerFuture = MediaController.Builder(this, SessionToken(this, ComponentName(this, PlaybackService::class.java))).buildAsync()

        setContent { MusicProTheme { AppRoot() } }
    }

    override fun onDestroy() { 
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        super.onDestroy() 
    }
}

// Función para verificar si hay internet
fun isNetworkAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    } else {
        @Suppress("DEPRECATION")
        val networkInfo = connectivityManager.activeNetworkInfo ?: return false
        @Suppress("DEPRECATION")
        return networkInfo.isConnected
    }
}

@Composable
fun AppRoot() {
    var tab by remember { mutableStateOf(0) }
    var showEqualizer by remember { mutableStateOf(false) }
    var lyrics by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun fetchLyrics() {
        val title = PlayerEngine.currentTitle
        val artist = PlayerEngine.currentArtist
        
        if (title.isNotBlank() && title != "Sin reproducción") {
            scope.launch {
                if (!isNetworkAvailable(context)) {
                    lyrics = "Sin conexión a internet. Conéctate para buscar la letra."
                    return@launch
                }
                
                lyrics = "Buscando..."
                try {
                    val results = LyricsApi.search(artist, title)
                    lyrics = if (results.isNotEmpty()) results.first().lyrics else "No se encontraron letras."
                } catch (e: Exception) {
                    lyrics = "Error al buscar la letra."
                }
            }
        }
    }

    LaunchedEffect(PlayerEngine.currentTitle) { 
        lyrics = ""; 
        fetchLyrics() 
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = CardSurface) {
                NavigationBarItem(
                    selected = tab == 0, onClick = { tab = 0 }, 
                    icon = { Icon(Icons.Default.MusicNote, contentDescription = null) }, 
                    label = { Text("Reproductor") }, 
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentPurple, selectedTextColor = AccentPurple, indicatorColor = Color.Transparent, unselectedIconColor = TextSecondary, unselectedTextColor = TextSecondary)
                )
                NavigationBarItem(
                    selected = tab == 1, onClick = { tab = 1 }, 
                    icon = { Icon(Icons.Default.Folder, contentDescription = null) }, 
                    label = { Text("Archivos") }, 
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentPurple, selectedTextColor = AccentPurple, indicatorColor = Color.Transparent, unselectedIconColor = TextSecondary, unselectedTextColor = TextSecondary)
                )
                NavigationBarItem(
                    selected = tab == 2, onClick = { tab = 2 }, 
                    icon = { Icon(Icons.Default.Language, contentDescription = null) }, 
                    label = { Text("Navegador") }, 
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentPurple, selectedTextColor = AccentPurple, indicatorColor = Color.Transparent, unselectedIconColor = TextSecondary, unselectedTextColor = TextSecondary)
                )
                // NUEVA PESTAÑA: EL SEGURO
                NavigationBarItem(
                    selected = tab == 3, onClick = { tab = 3 }, 
                    icon = { Icon(Icons.Default.Lock, contentDescription = null) }, 
                    label = { Text("Seguro") }, 
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentPurple, selectedTextColor = AccentPurple, indicatorColor = Color.Transparent, unselectedIconColor = TextSecondary, unselectedTextColor = TextSecondary)
                )
            }
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding).fillMaxSize()) {
            when (tab) {
                0 -> MusicProPlayerScreen(lyrics = lyrics, onSearchLyrics = { fetchLyrics() }, onOpenEqualizer = { showEqualizer = true })
                1 -> FilesScreen(onPlayAudio = { track -> PlayerEngine.playTrack(track); tab = 0 }, onPlayVideo = { track -> PlayerEngine.playTrack(track); tab = 0 })
                2 -> BrowserScreen()
                3 -> VaultScreen() // <--- Aquí llamamos a la nueva pantalla
            }
        }
    }
    if (showEqualizer) { EqualizerDialog(onDismiss = { showEqualizer = false }) }
}
