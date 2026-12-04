package com.myplayer.app.tv

import android.Manifest
import android.app.SearchManager
import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.myplayer.app.R
import com.myplayer.app.playback.MusicController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.myplayer.app.ui.components.WhatsNewDialog
import com.myplayer.app.ui.components.WhatsNewRepository
import com.myplayer.app.ui.myplayer.MyPlayerRemoteNotificationManager
import com.myplayer.app.ui.opentune.OpenTuneUiPrefs
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.myplayer.app.data.local.datastore.SettingsDataStore
import com.myplayer.app.ui.theme.AppUiTheme
import com.myplayer.app.ui.theme.CrimsonCustomPalette
import com.myplayer.app.ui.theme.MyPlayerTheme
import com.myplayer.app.ui.theme.ThemeState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Utility to detect if the current device is an Android TV / Google TV / Fire TV / Leanback Box.
 */
fun isTelevisionDevice(context: Context): Boolean {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    if (uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION) return true
    val pm = context.packageManager
    return pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
        pm.hasSystemFeature(PackageManager.FEATURE_TELEVISION)
}

/**
 * Dedicated Android TV / Google TV / Fire TV Activity for MyPlayer (`LEANBACK_LAUNCHER`).
 * - Handles TV Voice Search ("Play Arijit Singh on MyPlayer" via `MEDIA_PLAY_FROM_SEARCH`).
 * - Intercepts hardware TV remote media keys (Play/Pause, Next, Previous, Fast-Forward, Rewind)
 *   globally across every tab without needing focus on transport buttons.
 */
@AndroidEntryPoint
class TvMainActivity : ComponentActivity() {

    @Inject
    lateinit var musicController: MusicController

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    private var voiceQueryState by mutableStateOf<String?>(null)
    private var showWhatsNew by mutableStateOf(false)
    private var showStartupSplash by mutableStateOf(true)

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                MyPlayerRemoteNotificationManager.onNotificationPermissionGranted(this)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val themePrefs = getSharedPreferences("theme_sync_prefs", MODE_PRIVATE)
        val initialUiThemeKey = themePrefs.getString("app_ui_theme", AppUiTheme.ORIGINAL.key) ?: AppUiTheme.ORIGINAL.key
        val initialUiTheme = AppUiTheme.fromKey(initialUiThemeKey)
        val initialPaletteRaw = themePrefs.getString("crimson_custom_palette", "") ?: ""
        ThemeState.uiTheme = initialUiTheme
        ThemeState.isDarkMode = initialUiTheme != AppUiTheme.CRIMSON_POSTER
        ThemeState.crimsonPalette = CrimsonCustomPalette.deserialize(initialPaletteRaw)
        ThemeState.onUiThemeChanged = { nextTheme ->
            themePrefs.edit().putString("app_ui_theme", nextTheme.key).apply()
            lifecycleScope.launch { settingsDataStore.setUiThemeKey(nextTheme.key) }
        }
        ThemeState.onCrimsonPaletteChanged = { nextPalette ->
            val raw = nextPalette.serialize()
            themePrefs.edit().putString("crimson_custom_palette", raw).apply()
            lifecycleScope.launch { settingsDataStore.setCrimsonPaletteSerialized(raw) }
        }
        OpenTuneUiPrefs.load(this)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        MyPlayerRemoteNotificationManager.startAutoPolling(this)

        extractVoiceSearchQuery(intent)?.let { voiceQueryState = it }
        if (WhatsNewRepository.shouldShow(this)) {
            showWhatsNew = true
        }

        setContent {
            val savedUiThemeKey by settingsDataStore.uiThemeKey.collectAsStateWithLifecycle(initialValue = initialUiThemeKey)
            val savedPaletteRaw by settingsDataStore.crimsonPaletteSerialized.collectAsStateWithLifecycle(initialValue = initialPaletteRaw)
            LaunchedEffect(savedUiThemeKey) {
                val resolved = AppUiTheme.fromKey(savedUiThemeKey)
                ThemeState.uiTheme = resolved
                ThemeState.isDarkMode = resolved != AppUiTheme.CRIMSON_POSTER
                themePrefs.edit().putString("app_ui_theme", resolved.key).apply()
            }
            LaunchedEffect(savedPaletteRaw) {
                if (savedPaletteRaw.isNotBlank()) {
                    ThemeState.crimsonPalette = CrimsonCustomPalette.deserialize(savedPaletteRaw)
                    themePrefs.edit().putString("crimson_custom_palette", savedPaletteRaw).apply()
                }
            }
            MyPlayerTheme(darkTheme = ThemeState.effectiveDarkMode, uiTheme = ThemeState.uiTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    TvMainScreen(
                        initialVoiceQuery = voiceQueryState,
                        onConsumeVoiceQuery = { voiceQueryState = null }
                    )
                    if (showWhatsNew) {
                        WhatsNewDialog(
                            onDismiss = {
                                showWhatsNew = false
                                WhatsNewRepository.markSeen(this@TvMainActivity)
                            }
                        )
                    }
                    if (showStartupSplash) {
                        TvStartupSplash(onFinished = { showStartupSplash = false })
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractVoiceSearchQuery(intent)?.let { voiceQueryState = it }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                    musicController.playPause()
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PLAY -> {
                    if (!musicController.isPlaying.value) musicController.playPause()
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    if (musicController.isPlaying.value) musicController.playPause()
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_NEXT -> {
                    musicController.skipToNext()
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                    musicController.skipToPrevious()
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                    val dur = musicController.currentDuration.value.coerceAtLeast(10_000L)
                    val target = (musicController.currentPosition.value + 10_000L).coerceAtMost(dur)
                    musicController.seekTo(target)
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_REWIND -> {
                    val target = (musicController.currentPosition.value - 10_000L).coerceAtLeast(0L)
                    musicController.seekTo(target)
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun extractVoiceSearchQuery(intent: Intent?): String? {
        if (intent?.action != MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH) return null
        return intent.getStringExtra(SearchManager.QUERY)?.trim()?.takeIf { it.isNotBlank() }
    }
}

@Composable
private fun TvStartupSplash(onFinished: () -> Unit) {
    val badgeScale = remember { Animatable(0.72f) }
    val badgeAlpha = remember { Animatable(0f) }
    val ringScale = remember { Animatable(1f) }
    val ringAlpha = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            badgeAlpha.animateTo(1f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
        }
        badgeScale.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))

        delay(40L)
        launch {
            ringAlpha.snapTo(0.55f)
            ringAlpha.animateTo(0f, tween(durationMillis = 620, easing = FastOutSlowInEasing))
        }
        ringScale.animateTo(2.15f, tween(durationMillis = 620, easing = FastOutSlowInEasing))

        delay(140L)
        overlayAlpha.animateTo(0f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(116.dp)
                .scale(ringScale.value)
                .alpha(ringAlpha.value)
                .border(width = 2.dp, color = Color.White, shape = CircleShape)
        )
        Box(
            modifier = Modifier
                .size(116.dp)
                .scale(badgeScale.value)
                .alpha(badgeAlpha.value)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.inside_logo),
                contentDescription = "MyPlayer",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(72.dp)
            )
        }
    }
}