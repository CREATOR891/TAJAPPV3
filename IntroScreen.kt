package com.tajapp.nativeapp.ui.intro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

private val IntroBg = Color(0xFF06111F)

/** Full-screen intro video (res/raw/intro.mp4). No skip button; if it cannot play, the app simply continues. */
@Composable
fun IntroScreen(onFinished: () -> Unit) {
    val context = LocalContext.current
    val finished = remember { mutableStateOf(false) }
    val finish = rememberUpdatedState({
        if (!finished.value) { finished.value = true; onFinished() }
    })

    val player = remember {
        val id = context.resources.getIdentifier("intro", "raw", context.packageName)
        if (id == 0) null else ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri("android.resource://${context.packageName}/$id"))
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = true
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) finish.value()
                }
                override fun onPlayerError(error: PlaybackException) { finish.value() }
            })
            prepare()
        }
    }

    LaunchedEffect(player) { if (player == null) finish.value() }
    DisposableEffect(player) { onDispose { player?.release() } }

    Box(Modifier.fillMaxSize().background(IntroBg)) {
        if (player != null) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        setShutterBackgroundColor(0xFF06111F.toInt())
                    }
                }
            )
        }
    }
}
