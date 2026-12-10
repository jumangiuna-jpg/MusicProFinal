package com.mireproductor.app

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.delay

@Composable
fun MusicProScreen(onBack: () -> Unit, onOpenVault: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    val player = PlayerEngine.player
    
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var seeking by remember { mutableStateOf(false) }

    // Forzar modo retrato al entrar
    LaunchedEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    LaunchedEffect(Unit) {
        while (true) {
            if (!seeking) position = player.currentPosition.coerceAtLeast(0L)
            duration = player.duration.coerceAtLeast(0L)
            delay(500)
        }
    }

    val canVideo = PlayerEngine.hasVideo && !PlayerEngine.audioOnly

    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp)) {
        // BARRA SUPERIOR YOUTUBE MUSIC
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Cerrar", tint = Color.White) }
            
            // Botón de Audio / Video (Centro)
            if (PlayerEngine.hasVideo || PlayerEngine.audioOnly) {
                Row(
                    Modifier.background(Color(0xFF222222), RoundedCornerShape(20.dp)).padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { PlayerEngine.applyAudioOnly(true) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Headset, contentDescription = "Audio", tint = if (PlayerEngine.audioOnly) Color.White else Color.Gray)
                    }
                    IconButton(onClick = { PlayerEngine.applyAudioOnly(false) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.PlayCircle, contentDescription = "Video", tint = if (!PlayerEngine.audioOnly) Color.White else Color.Gray)
                    }
                }
            }

            // Menú (Bóveda oculta)
            IconButton(onClick = onOpenVault) { Icon(Icons.Default.MoreVert, contentDescription = "Bóveda", tint = Color.White) }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // VIDEO O CARÁTULA
        Box(Modifier.fillMaxWidth().aspectRatio(16f/9f).clip(RoundedCornerShape(12.dp)).background(Color.Black)) {
            if (canVideo) {
                AndroidView(
                    factory = { ctx -> PlayerView(ctx).apply { useController = false; resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT; this.player = PlayerEngine.player } }, 
                    modifier = Modifier.fillMaxSize()
                )
                // Botón Pantalla Completa
                IconButton(
                    onClick = { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                ) { Icon(Icons.Default.Fullscreen, contentDescription = "Fullscreen", tint = Color.White) }
            } else {
                val artUri = player.currentMediaItem?.mediaMetadata?.artworkUri
                Image(
                    painter = rememberAsyncImagePainter(artUri), 
                    contentDescription = null, 
                    contentScale = ContentScale.Crop, 
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // INFO DE LA CANCIÓN
        Text(PlayerEngine.currentTitle, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(PlayerEngine.currentArtist, color = Color.Gray, fontSize = 16.sp, maxLines = 1)

        Spacer(modifier = Modifier.height(24.dp))

        // BARRA DE PROGRESO
        Slider(
            value = position.toFloat().coerceIn(0f, duration.coerceAtLeast(1L).toFloat()),
            onValueChange = { seeking = true; position = it.toLong() },
            onValueChangeFinished = { player.seekTo(position); seeking = false },
            valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White, inactiveTrackColor = Color.DarkGray)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(position), color = Color.Gray, fontSize = 12.sp)
            Text(formatTime(duration), color = Color.Gray, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.weight(1f))

        // CONTROLES INFERIORES
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { player.seekToPrevious() }) { Icon(Icons.Default.SkipPrevious, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp)) }
            IconButton(onClick = { PlayerEngine.togglePlayPause() }, modifier = Modifier.size(72.dp).background(Color.White, CircleShape)) {
                Icon(if (PlayerEngine.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(40.dp))
            }
            IconButton(onClick = { player.seekToNext() }) { Icon(Icons.Default.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp)) }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

private fun formatTime(ms: Long): String {
    val total = ms / 1000
    return "%d:%02d".format(total / 60, total % 60)
}
