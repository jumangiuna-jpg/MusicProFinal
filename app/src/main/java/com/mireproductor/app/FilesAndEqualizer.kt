package com.mireproductor.app

import android.media.audiofx.Equalizer
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FilesScreen(onPlayAudio: (Track) -> Unit, onPlayVideo: (Track) -> Unit) {
    var tab by remember { mutableStateOf(0) }
    var audioList by remember { mutableStateOf<List<Track>>(emptyList()) }
    var videoList by remember { mutableStateOf<List<Track>>(emptyList()) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val loader = LocalMediaLoader(context)
        audioList = loader.loadAudio()
        videoList = loader.loadVideo()
    }

    Column(Modifier.fillMaxSize().background(BgDarkBottom).padding(16.dp)) {
        Text("Archivos", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        
        Row(Modifier.fillMaxWidth().background(CardSurface, RoundedCornerShape(12.dp)).padding(4.dp)) {
            Button(
                onClick = { tab = 0 },
                colors = ButtonDefaults.buttonColors(containerColor = if (tab == 0) AccentPurple else Color.Transparent, contentColor = if (tab == 0) Color.White else TextSecondary),
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)
            ) { Text("Música") }
            Button(
                onClick = { tab = 1 },
                colors = ButtonDefaults.buttonColors(containerColor = if (tab == 1) AccentPurple else Color.Transparent, contentColor = if (tab == 1) Color.White else TextSecondary),
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)
            ) { Text("Videos") }
        }
        
        Spacer(Modifier.height(16.dp))
        
        val currentList = if (tab == 0) audioList else videoList
        if (currentList.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No se encontraron archivos.", color = TextSecondary) }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(currentList) { track ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { if (tab == 0) onPlayAudio(track) else onPlayVideo(track) },
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (tab == 0) Icons.Default.MusicNote else Icons.Default.PlayCircle, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(track.title, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.artist, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EqualizerDialog(onDismiss: () -> Unit) {
    val eq = PlayerEngine.getEqualizer()
    if (eq == null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Ecualizador") },
            text = { Text("Reproduce una canción primero.") },
            confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ecualizador") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                val bands = eq.numberOfBands.toInt()
                val minLevel = eq.bandLevelRange[0].toFloat()
                val maxLevel = eq.bandLevelRange[1].toFloat()
                val levels = remember(eq) { mutableStateListOf<Int>().apply { for (i in 0 until bands) add(eq.getBandLevel(i.toShort()).toInt()) } }
                
                for (i in 0 until bands) {
                    val hz = eq.getCenterFreq(i.toShort()) / 1000
                    val label = if (hz >= 1000) "${hz / 1000} kHz" else "$hz Hz"
                    Text("$label: ${levels[i] / 100} dB", color = TextPrimary)
                    Slider(
                        value = levels[i].toFloat(),
                        valueRange = minLevel..maxLevel,
                        onValueChange = { v ->
                            levels[i] = v.toInt()
                            eq.setBandLevel(i.toShort(), v.toInt().toShort())
                        }
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}
