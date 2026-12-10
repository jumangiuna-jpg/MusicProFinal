package com.mireproductor.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause // <-- ESTA ERA LA IMPORTACIÓN QUE FALTABA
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
import coil.compose.rememberAsyncImagePainter

@Composable
fun HomeScreen(onTrackSelected: () -> Unit) {
    val context = LocalContext.current
    var audioList by remember { mutableStateOf<List<Track>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        audioList = LocalMediaLoader(context).loadAudio()
    }

    Column(Modifier.fillMaxSize().background(Color(0xFF0F0F13))) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Red, modifier = Modifier.size(32.dp))
            Text(" Music", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        if (audioList.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay música local", color = Color.Gray)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(audioList) { index, track ->
                    Column(
                        modifier = Modifier.clickable { 
                            PlayerEngine.playPlaylist(audioList, index)
                            onTrackSelected()
                        }
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(track.albumArtUri ?: track.uri),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)).background(Color.DarkGray)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(track.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(track.artist, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                    }
                }
            }
        }

        if (PlayerEngine.currentTitle != "Sin reproducción") {
            Surface(color = Color(0xFF1E1E24), modifier = Modifier.fillMaxWidth().clickable { onTrackSelected() }) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    val artUri = PlayerEngine.player.currentMediaItem?.mediaMetadata?.artworkUri
                    Image(
                        painter = rememberAsyncImagePainter(artUri),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(4.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(PlayerEngine.currentTitle, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
                        Text(PlayerEngine.currentArtist, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                    }
                    IconButton(onClick = { PlayerEngine.togglePlayPause() }) {
                        Icon(if (PlayerEngine.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }
    }
}
