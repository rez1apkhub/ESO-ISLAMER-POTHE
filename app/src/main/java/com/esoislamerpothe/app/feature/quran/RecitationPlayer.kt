package com.esoislamerpothe.app.feature.quran

import android.media.MediaPlayer
import android.media.AudioAttributes
import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalContext

/** Plays user-selected local audio only; no unverified remote recordings. */
internal class RecitationPlayer(private val context: android.content.Context) {
    private var player: MediaPlayer? = null
    var status by mutableStateOf("অডিও নির্বাচন করুন")
        private set
    var playing by mutableStateOf(false)
        private set
    var ready by mutableStateOf(false)
        private set
    var duration by mutableIntStateOf(0)
        private set
    var position by mutableIntStateOf(0)
        private set
    var repeat by mutableStateOf(false)
        private set
    fun refresh() { if (ready) position = runCatching { player?.currentPosition ?: 0 }.getOrDefault(0) }
    fun seek(ms: Int) { if (ready) runCatching { player?.seekTo(ms.coerceIn(0, duration)); position = ms.coerceIn(0, duration) } }
    fun toggleRepeat() { repeat = !repeat; if (ready) player?.isLooping = repeat }
    fun load(uri: android.net.Uri) {
        close(); status = "অডিও প্রস্তুত হচ্ছে…"
        val p = MediaPlayer(); player = p
        try {
            p.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            p.setDataSource(context, uri)
            p.setOnPreparedListener { if (player === p) { ready = true; duration = p.duration.coerceAtLeast(0); p.isLooping = repeat; status = "অডিও প্রস্তুত" } }
            p.setOnCompletionListener { if (player === p) { playing = false; status = "অডিও শেষ" } }
            p.setOnErrorListener { _, _, _ -> if (player === p) { close(); status = "অডিও চালানো যায়নি" }; true }
            p.prepareAsync()
        } catch (e: Exception) { close(); status = "অডিও খোলা যায়নি" }
    }
    fun toggle() { if (!ready) return; try { if (playing) pause() else { player?.start(); playing = true; status = "চলছে" } } catch (e: Exception) { close(); status = "অডিও চালানো যায়নি" } }
    fun pause() { if (playing) { runCatching { player?.pause() }; playing = false; status = "বিরতি" } }
    fun close() { val old = player; player = null; runCatching { old?.release() }; ready = false; playing = false; duration = 0; position = 0 }
}

@Composable
internal fun rememberRecitationPlayer(): RecitationPlayer {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val player = remember(context) { RecitationPlayer(context.applicationContext) }
    DisposableEffect(player, owner) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) player.pause() }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer); player.close() }
    }
    LaunchedEffect(player) { while (true) { player.refresh(); kotlinx.coroutines.delay(500) } }
    return player
}
