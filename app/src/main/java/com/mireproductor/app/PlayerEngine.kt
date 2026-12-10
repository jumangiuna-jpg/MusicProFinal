package com.mireproductor.app

import android.content.Context
import android.content.pm.ActivityInfo
import android.media.audiofx.Equalizer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

object PlayerEngine {
    lateinit var player: ExoPlayer
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var currentTitle by mutableStateOf("Sin reproducción")
        private set
    var currentArtist by mutableStateOf("")
        private set
    var hasVideo by mutableStateOf(false)
        private set
    var audioOnly by mutableStateOf(false)
        private set
    private var equalizer: Equalizer? = null

    fun init(context: Context) {
        if (::player.isInitialized) return
        player = ExoPlayer.Builder(context.applicationContext)
            .setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(), true)
            .setHandleAudioBecomingNoisy(true).build()

        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlayingNow: Boolean) { isPlaying = isPlayingNow }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentTitle = mediaItem?.mediaMetadata?.title?.toString() ?: "Sin reproducción"
                currentArtist = mediaItem?.mediaMetadata?.artist?.toString() ?: ""
                hasVideo = player.currentTracks.groups.any { it.type == C.TRACK_TYPE_VIDEO && it.length > 0 }
            }
            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                hasVideo = tracks.groups.any { it.type == C.TRACK_TYPE_VIDEO && it.length > 0 }
            }
        })
    }

    fun playPlaylist(tracks: List<Track>, startIndex: Int) {
        if (tracks.isEmpty()) return
        val mediaItems = tracks.map { it.toMediaItem() }
        player.setMediaItems(mediaItems, startIndex, 0L)
        player.prepare()
        player.play()
    }

    fun playAll(tracks: List<Track>) { playPlaylist(tracks, 0) }
    fun togglePlayPause() { if (isPlaying) player.pause() else player.play() }
    
    fun applyAudioOnly(enabled: Boolean) {
        audioOnly = enabled
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, enabled).build()
    }

    fun getEqualizer(): Equalizer? {
        if (player.audioSessionId == 0) return null
        if (equalizer == null) equalizer = try { Equalizer(0, player.audioSessionId).apply { setEnabled(true) } } catch (e: Exception) { null }
        return equalizer
    }
}
