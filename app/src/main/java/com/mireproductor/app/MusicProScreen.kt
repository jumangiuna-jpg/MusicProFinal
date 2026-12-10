package com.mireproductor.app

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
fun MusicProPlayerScreen(lyrics: String, onSearchLyrics: () -> Unit, onOpenEqualizer: () -> Unit) {
    val player = PlayerEngine.player
    var selectedTab by remember { mutableIntStateOf(0) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var seeking by remember { mutableStateOf(false) }
    var liked by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            if (!seeking) position = player.currentPosition.coerceAtLeast(0L)
            duration = player.duration.coerceAtLeast(0L)
            delay(500)
        }
    }

    val bgBrush = Brush.verticalGradient(colors = listOf(BgDarkTop, Color(0xFF231446), BgDarkBottom))
    val canVideo = PlayerEngine.hasVideo && !PlayerEngine.audioOnly

    Column(
        modifier = Modifier.fillMaxSize().background(bgBrush).padding(horizontal = 20.dp, vertical = 16.dp).verticalScroll(rememberScrollState())
    ) {
        // BARRA SUPERIOR
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = { }) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minimize", tint = TextPrimary) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { selectedTab = 0 }) { Text("Song", color = if (selectedTab == 0) TextPrimary else TextSecondary, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal, fontSize = 16.sp) }
                Text("|", color = TextSecondary)
                TextButton(onClick = { selectedTab = 1 }) { Text("Lyrics", color = if (selectedTab == 1) TextPrimary else TextSecondary, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal, fontSize = 16.sp) }
            }
            IconButton(onClick = onOpenEqualizer) { Icon(Icons.Default.Equalizer, contentDescription = "Ecualizador", tint = TextPrimary) }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // PORTADA O VIDEO
        if (selectedTab == 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(AccentPink, AccentPurple)))
                    .clickable { if (canVideo) isFullscreen = true }
            ) {
                if (canVideo) {
                    // REPRODUCTOR DE VIDEO BONITO CON CONTROLES ACTIVADOS
                    AndroidView(
                        factory = { ctx -> 
                            PlayerView(ctx).apply { 
                                useController = true // <--- ESTO ACTIVA LOS BOTONES BONITOS NATIVOS
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                this.player = PlayerEngine.player 
                            } 
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // IMAGEN DE LA CARÁTULA DE LA MÚSICA
                    val artUri = player.currentMediaItem?.mediaMetadata?.artworkUri
                    if (artUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(artUri),
                            contentDescription = "Carátula",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Si la canción no tiene foto, mostramos un icono por defecto
                        Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.align(Alignment.Center).size(120.dp), tint = Color.White)
                    }
                }

                SmallFloatingActionButton(
                    onClick = { liked = !liked },
                    shape = CircleShape,
                    containerColor = Color(0x88241C3B),
                    contentColor = if (liked) AccentPink else Color.White,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = "Favorite")
                }
            }
        } else {
            // LETRAS
            Column(Modifier.fillMaxWidth().height(350.dp).clip(RoundedCornerShape(24.dp)).background(CardSurface).padding(16.dp).verticalScroll(rememberScrollState())) {
                Text("Letra de la canción", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(lyrics.ifBlank { "Buscando letra..." }, color = TextSecondary, fontSize = 16.sp, lineHeight = 24.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // TÍTULO Y ARTISTA
        Text(text = PlayerEngine.currentTitle, color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = PlayerEngine.currentArtist, color = TextSecondary, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)

        Spacer(modifier = Modifier.height(14.dp))

        // BARRA DE PROGRESO
        Slider(
            value = position.toFloat().coerceIn(0f, duration.coerceAtLeast(1L).toFloat()),
            onValueChange = { seeking = true; position = it.toLong() },
            onValueChangeFinished = { player.seekTo(position); seeking = false },
            valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White, inactiveTrackColor = Color.White.copy(alpha = 0.25f))
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(position), color = TextSecondary, fontSize = 12.sp)
            Text(formatTime(duration), color = TextSecondary, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // CONTROLES DE MÚSICA
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { player.seekToPrevious() }) { Icon(Icons.Default.SkipPrevious, contentDescription = "Ant", tint = Color.White, modifier = Modifier.size(40.dp)) }
            FloatingActionButton(onClick = { PlayerEngine.togglePlayPause() }, containerColor = AccentPurple, modifier = Modifier.size(72.dp)) {
                Icon(if (PlayerEngine.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(40.dp))
            }
            IconButton(onClick = { player.seekToNext() }) { Icon(Icons.Default.SkipNext, contentDescription = "Sig", tint = Color.White, modifier = Modifier.size(40.dp)) }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN SOLO AUDIO
        if (canVideo || PlayerEngine.audioOnly) {
            OutlinedButton(onClick = { PlayerEngine.applyAudioOnly(!PlayerEngine.audioOnly) }, modifier = Modifier.align(Alignment.CenterHorizontally), colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary), border = androidx.compose.foundation.BorderStroke(1.dp, TextSecondary)) {
                Icon(if (PlayerEngine.audioOnly) Icons.Default.MusicVideo else Icons.Default.MusicNote, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (PlayerEngine.audioOnly) "Ver Video" else "Solo Audio")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }

    // PANTALLA COMPLETA CON CONTROLES
    if (isFullscreen && canVideo) {
        androidx.activity.compose.BackHandler { isFullscreen = false }
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                factory = { ctx -> 
                    PlayerView(ctx).apply { 
                        useController = true // Controles en pantalla completa
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        this.player = PlayerEngine.player 
                    } 
                }, 
                modifier = Modifier.fillMaxSize()
            )
            IconButton(onClick = { isFullscreen = false }, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) { 
                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White, modifier = Modifier.size(36.dp)) 
            }
        }
    }
}

private fun formatTime(ms: Long): String { val total = ms / 1000; return "%d:%02d".format(total / 60, total % 60) }
