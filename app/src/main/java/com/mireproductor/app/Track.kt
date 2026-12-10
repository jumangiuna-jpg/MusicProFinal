package com.mireproductor.app

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

// Agregamos el campo "albumArtUri" para guardar la foto
data class Track(val title: String, val artist: String, val uri: Uri, val albumArtUri: Uri?, val isVideo: Boolean) {
    fun toMediaItem(): MediaItem = MediaItem.Builder()
        .setMediaId(uri.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setArtworkUri(albumArtUri) // Aquí pasamos la foto al reproductor
                .build()
        )
        .build()
}

class LocalMediaLoader(private val context: Context) {
    fun loadAudio(): List<Track> {
        val tracks = mutableListOf<Track>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID, 
            MediaStore.Audio.Media.TITLE, 
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM_ID // ID del álbum para buscar la foto
        )
        val cursor = context.contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, projection, null, null, null)
        cursor?.use {
            val idCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumIdCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            
            while (it.moveToNext()) {
                val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, it.getLong(idCol))
                val albumId = it.getLong(albumIdCol)
                // Uri especial para la carátula del álbum
                val albumArtUri = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId)
                
                tracks.add(Track(
                    it.getString(titleCol) ?: "Desconocido", 
                    it.getString(artistCol) ?: "Desconocido", 
                    uri, 
                    albumArtUri, 
                    false
                ))
            }
        }
        return tracks
    }

    fun loadVideo(): List<Track> {
        val tracks = mutableListOf<Track>()
        val projection = arrayOf(MediaStore.Video.Media._ID, MediaStore.Video.Media.TITLE)
        val cursor = context.contentResolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, projection, null, null, null)
        cursor?.use {
            val idCol = it.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val titleCol = it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
            while (it.moveToNext()) {
                val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, it.getLong(idCol))
                // Los videos no tienen "albumArt" tradicional, usamos null
                tracks.add(Track(it.getString(titleCol) ?: "Video", "Video local", uri, null, true))
            }
        }
        return tracks
    }
}
