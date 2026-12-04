package com.myplayer.app.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myplayer.app.data.preferences.AudioQualityTier
import com.myplayer.app.data.preferences.ClarityOutputPreset
import com.myplayer.app.data.preferences.Eq15Preset
import com.myplayer.app.data.preferences.LoudnessMode
import com.myplayer.app.data.preferences.SpatialMode
import com.myplayer.app.data.sponsorblock.SponsorBlockManager
import com.myplayer.app.sync.LtConnectionState
import com.myplayer.app.sync.SyncConnectionState
import com.myplayer.app.sync.ui.SyncPlayViewModel
import com.myplayer.app.ui.opentune.OpenTuneUiPrefs
import com.myplayer.app.ui.screens.settings.ManualUpdateState
import com.myplayer.app.ui.screens.settings.SettingsViewModel

@Composable
fun TvAudioLabAndSettingsTab(
    tvExtrasViewModel: TvExtrasViewModel,
    settingsViewModel: SettingsViewModel,
    syncPlayViewModel: SyncPlayViewModel
) {
    val context = LocalContext.current
    val audioState by tvExtrasViewModel.audioState.collectAsStateWithLifecycle()
    val autoplayEnabled by tvExtrasViewModel.autoplayEnabled.collectAsStateWithLifecycle()
    val usbStatus by tvExtrasViewModel.usbDacStatus.collectAsStateWithLifecycle()
    val castDevices by tvExtrasViewModel.castDevices.collectAsStateWithLifecycle()
    val activeCast by tvExtrasViewModel.activeCastDevice.collectAsStateWithLifecycle()
    val isScanningCast by tvExtrasViewModel.isScanningCast.collectAsStateWithLifecycle()
    val castStatusMsg by tvExtrasViewModel.castStatusMessage.collectAsStateWithLifecycle()
    val autoEqEntries by tvExtrasViewModel.autoEqEntries.collectAsStateWithLifecycle()
    val autoEqLoading by tvExtrasViewModel.autoEqLoading.collectAsStateWithLifecycle()
    val autoEqStatus by tvExtrasViewModel.autoEqStatus.collectAsStateWithLifecycle()
    val updateState by settingsViewModel.updateState.collectAsStateWithLifecycle()
    val syncLanState by syncPlayViewModel.uiState.collectAsStateWithLifecycle()
    val listenTogetherState by syncPlayViewModel.ltState.collectAsStateWithLifecycle()

    var section by remember { mutableStateOf(0) } // 0=Audio & DSP, 1=EQ & AutoEq, 2=SponsorBlock & Cast, 3=SyncPlay & Updates, 4=8D/16D & Stage
    var autoEqQuery by remember { mutableStateOf("") }

    val qualityList = AudioQualityTier.entries
    val eqPresetList = Eq15Preset.entries
    val clarityList = ClarityOutputPreset.entries
    val loudnessList = LoudnessMode.entries
    val spatialList = SpatialMode.entries
    val crossmixStyleList = com.myplayer.app.playback.dsp.MyPlayerCrossmixStyle.entries
    val orbitModeList = com.myplayer.app.myplayerfx.audio.SpatialOrbitMode.entries
    val stagePresets = com.myplayer.app.myplayerfx.stage.StagePresets.All
    val stageWalls = com.myplayer.app.myplayerfx.stage.StageWalls.entries
    val stageSpeakers = com.myplayer.app.myplayerfx.stage.StageSpeakers.entries
    val bridge = com.myplayer.app.ui.myplayer.MyPlayerAudioFxDspBridge
    val stageState by bridge.stage.collectAsStateWithLifecycle()
    val myplayerState = com.myplayer.app.ui.myplayer.rememberMyPlayerUiStateHolder()

    var orbitMode by remember { mutableStateOf(bridge.orbitMode) }
    var orbitSpeedHz by remember { mutableFloatStateOf(bridge.orbitSpeedHz) }
    var orbitDepth by remember { mutableFloatStateOf(bridge.orbitDepth) }
    var lowOrbitDepth by remember { mutableFloatStateOf(bridge.lowOrbitDepth) }
    var lowOrbitSpeedHz by remember { mutableFloatStateOf(bridge.lowOrbitSpeedHz) }
    var lowOrbitAngleDeg by remember { mutableFloatStateOf(bridge.lowOrbitAngleDeg) }
    var midOrbitDepth by remember { mutableFloatStateOf(bridge.midOrbitDepth) }
    var midOrbitSpeedHz by remember { mutableFloatStateOf(bridge.midOrbitSpeedHz) }
    var midOrbitAngleDeg by remember { mutableFloatStateOf(bridge.midOrbitAngleDeg) }
    var highOrbitDepth by remember { mutableFloatStateOf(bridge.highOrbitDepth) }
    var highOrbitSpeedHz by remember { mutableFloatStateOf(bridge.highOrbitSpeedHz) }
    var highOrbitAngleDeg by remember { mutableFloatStateOf(bridge.highOrbitAngleDeg) }
    var soundstageWidth by remember { mutableFloatStateOf(bridge.soundstageWidth) }
    var headphoneSurroundPlus by remember { mutableStateOf(bridge.headphoneSurroundPlus) }
    var band1SubDepth by remember { mutableFloatStateOf(bridge.band1SubDepth) }
    var band1SubSpeedHz by remember { mutableFloatStateOf(bridge.band1SubSpeedHz) }
    var band1SubAngleDeg by remember { mutableFloatStateOf(bridge.band1SubAngleDeg) }
    var band2BassDepth by remember { mutableFloatStateOf(bridge.band2BassDepth) }
    var band2BassSpeedHz by remember { mutableFloatStateOf(bridge.band2BassSpeedHz) }
    var band2BassAngleDeg by remember { mutableFloatStateOf(bridge.band2BassAngleDeg) }
    var band3MidDepth by remember { mutableFloatStateOf(bridge.band3MidDepth) }
    var band3MidSpeedHz by remember { mutableFloatStateOf(bridge.band3MidSpeedHz) }
    var band3MidAngleDeg by remember { mutableFloatStateOf(bridge.band3MidAngleDeg) }
    var band4PresenceDepth by remember { mutableFloatStateOf(bridge.band4PresenceDepth) }
    var band4PresenceSpeedHz by remember { mutableFloatStateOf(bridge.band4PresenceSpeedHz) }
    var band4PresenceAngleDeg by remember { mutableFloatStateOf(bridge.band4PresenceAngleDeg) }
    var band5AirDepth by remember { mutableFloatStateOf(bridge.band5AirDepth) }
    var band5AirSpeedHz by remember { mutableFloatStateOf(bridge.band5AirSpeedHz) }
    var band5AirAngleDeg by remember { mutableFloatStateOf(bridge.band5AirAngleDeg) }
    var crossmixStyle by remember { mutableStateOf(bridge.crossmixStyle) }

    LaunchedEffect(
        orbitMode, orbitSpeedHz, orbitDepth,
        lowOrbitDepth, lowOrbitSpeedHz, lowOrbitAngleDeg,
        midOrbitDepth, midOrbitSpeedHz, midOrbitAngleDeg,
        highOrbitDepth, highOrbitSpeedHz, highOrbitAngleDeg,
        soundstageWidth, headphoneSurroundPlus,
        band1SubDepth, band1SubSpeedHz, band1SubAngleDeg,
        band2BassDepth, band2BassSpeedHz, band2BassAngleDeg,
        band3MidDepth, band3MidSpeedHz, band3MidAngleDeg,
        band4PresenceDepth, band4PresenceSpeedHz, band4PresenceAngleDeg,
        band5AirDepth, band5AirSpeedHz, band5AirAngleDeg,
        crossmixStyle
    ) {
        bridge.orbitMode = orbitMode
        bridge.orbitSpeedHz = orbitSpeedHz
        bridge.orbitDepth = orbitDepth
        bridge.lowOrbitDepth = lowOrbitDepth
        bridge.lowOrbitSpeedHz = lowOrbitSpeedHz
        bridge.lowOrbitAngleDeg = lowOrbitAngleDeg
        bridge.midOrbitDepth = midOrbitDepth
        bridge.midOrbitSpeedHz = midOrbitSpeedHz
        bridge.midOrbitAngleDeg = midOrbitAngleDeg
        bridge.highOrbitDepth = highOrbitDepth
        bridge.highOrbitSpeedHz = highOrbitSpeedHz
        bridge.highOrbitAngleDeg = highOrbitAngleDeg
        bridge.soundstageWidth = soundstageWidth
        bridge.headphoneSurroundPlus = headphoneSurroundPlus
        bridge.band1SubDepth = band1SubDepth
        bridge.band1SubSpeedHz = band1SubSpeedHz
        bridge.band1SubAngleDeg = band1SubAngleDeg
        bridge.band2BassDepth = band2BassDepth
        bridge.band2BassSpeedHz = band2BassSpeedHz
        bridge.band2BassAngleDeg = band2BassAngleDeg
        bridge.band3MidDepth = band3MidDepth
        bridge.band3MidSpeedHz = band3MidSpeedHz
        bridge.band3MidAngleDeg = band3MidAngleDeg
        bridge.band4PresenceDepth = band4PresenceDepth
        bridge.band4PresenceSpeedHz = band4PresenceSpeedHz
        bridge.band4PresenceAngleDeg = band4PresenceAngleDeg
        bridge.band5AirDepth = band5AirDepth
        bridge.band5AirSpeedHz = band5AirSpeedHz
        bridge.band5AirAngleDeg = band5AirAngleDeg
        bridge.crossmixStyle = crossmixStyle
        bridge.pushFx()
        bridge.saveFineTune(context)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 18.dp)
        ) {
            item {
                TvActionChip(
                    label = "Audio & DSP",
                    icon = Icons.Rounded.Tune,
                    selected = section == 0,
                    onClick = { section = 0 }
                )
            }
            item {
                TvActionChip(
                    label = "8D / 16D / 5-Band & Stage",
                    icon = Icons.Rounded.SpatialAudio,
                    selected = section == 4,
                    onClick = { section = 4 }
                )
            }
            item {
                TvActionChip(
                    label = "15-Band EQ & AutoEq",
                    icon = Icons.Rounded.Equalizer,
                    selected = section == 1,
                    onClick = {
                        section = 1
                        tvExtrasViewModel.loadAutoEqIndexIfNeeded()
                    }
                )
            }
            item {
                TvActionChip(
                    label = "SponsorBlock & Cast",
                    icon = Icons.Rounded.Cast,
                    selected = section == 2,
                    onClick = { section = 2 }
                )
            }
            item {
                TvActionChip(
                    label = "SyncPlay & Updates",
                    icon = Icons.Rounded.Groups,
                    selected = section == 3,
                    onClick = { section = 3 }
                )
            }
        }

        when (section) {
            // ── SECTION 0: AUDIO QUALITY, SPATIAL, CLARITY, CROSSFADE, BIT-PERFECT USB ──
            0 -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        TvSectionHeader(
                            title = "Audio Quality & Playback Engine",
                            subtitle = "Use D-Pad Left / Right or OK on any stepper to switch values"
                        )
                    }
                    item {
                        val idx = qualityList.indexOf(audioState.streamingQuality).coerceAtLeast(0)
                        TvStepperCard(
                            title = "Streaming Quality",
                            subtitle = audioState.streamingQuality.subtitle,
                            valueText = audioState.streamingQuality.title,
                            icon = Icons.Rounded.HighQuality,
                            onPrevious = {
                                val prev = qualityList[(idx - 1 + qualityList.size) % qualityList.size]
                                tvExtrasViewModel.setStreamingQuality(prev)
                            },
                            onNext = {
                                val next = qualityList[(idx + 1) % qualityList.size]
                                tvExtrasViewModel.setStreamingQuality(next)
                            }
                        )
                    }
                    item {
                        val idx = qualityList.indexOf(audioState.downloadQuality).coerceAtLeast(0)
                        TvStepperCard(
                            title = "Offline Download Quality",
                            subtitle = audioState.downloadQuality.subtitle,
                            valueText = audioState.downloadQuality.title,
                            icon = Icons.Rounded.Download,
                            onPrevious = {
                                val prev = qualityList[(idx - 1 + qualityList.size) % qualityList.size]
                                tvExtrasViewModel.setDownloadQuality(prev)
                            },
                            onNext = {
                                val next = qualityList[(idx + 1) % qualityList.size]
                                tvExtrasViewModel.setDownloadQuality(next)
                            }
                        )
                    }
                    item {
                        val hiResRates = com.myplayer.app.data.preferences.PhoneHiResSampleRate.entries
                        val currentRate = com.myplayer.app.data.preferences.PhoneHiResSampleRate.fromHz(audioState.phoneHiResSampleRateHz)
                        val rIdx = hiResRates.indexOf(currentRate).coerceAtLeast(0)
                        TvStepperCard(
                            title = "Hi-Res Output Sample Rate",
                            subtitle = currentRate.subtitle,
                            valueText = currentRate.label,
                            icon = Icons.Rounded.GraphicEq,
                            onPrevious = {
                                val prev = hiResRates[(rIdx - 1 + hiResRates.size) % hiResRates.size]
                                tvExtrasViewModel.setPhoneHiResSampleRateHz(prev.hz)
                            },
                            onNext = {
                                val next = hiResRates[(rIdx + 1) % hiResRates.size]
                                tvExtrasViewModel.setPhoneHiResSampleRateHz(next.hz)
                            }
                        )
                    }
                    item {
                        val uiThemes = com.myplayer.app.ui.theme.AppUiTheme.entries
                        val tIdx = uiThemes.indexOf(com.myplayer.app.ui.theme.ThemeState.uiTheme).coerceAtLeast(0)
                        TvStepperCard(
                            title = "App UI Theme (Dual UI)",
                            subtitle = com.myplayer.app.ui.theme.ThemeState.uiTheme.tagline,
                            valueText = com.myplayer.app.ui.theme.ThemeState.uiTheme.displayName,
                            icon = Icons.Rounded.Palette,
                            onPrevious = {
                                com.myplayer.app.ui.theme.ThemeState.setUiTheme(
                                    uiThemes[(tIdx - 1 + uiThemes.size) % uiThemes.size]
                                )
                            },
                            onNext = {
                                com.myplayer.app.ui.theme.ThemeState.setUiTheme(
                                    uiThemes[(tIdx + 1) % uiThemes.size]
                                )
                            }
                        )
                    }
                    if (com.myplayer.app.ui.theme.ThemeState.isCrimsonTheme) {
                        item {
                            val presets = com.myplayer.app.ui.theme.CrimsonPalettePresets
                            val curIdx = presets.indexOfFirst {
                                it.palette == com.myplayer.app.ui.theme.ThemeState.crimsonPalette
                            }.coerceAtLeast(0)
                            TvStepperCard(
                                title = "Crimson Color Studio Preset",
                                subtitle = "Neo-Brutalist color palette across bands & surfaces",
                                valueText = presets[curIdx].name,
                                icon = Icons.Rounded.ColorLens,
                                onPrevious = {
                                    val prev = presets[(curIdx - 1 + presets.size) % presets.size]
                                    com.myplayer.app.ui.theme.ThemeState.setCrimsonPalette(prev.palette)
                                },
                                onNext = {
                                    val next = presets[(curIdx + 1) % presets.size]
                                    com.myplayer.app.ui.theme.ThemeState.setCrimsonPalette(next.palette)
                                }
                            )
                        }
                    }
                    item {
                        TvToggleCard(
                            title = "Studio Master Clarity Engine",
                            subtitle = "64-bit native C++ DSP mastering chain for TV speakers & soundbars",
                            checked = audioState.studioMasterClarity,
                            icon = Icons.Rounded.AutoAwesome,
                            onToggle = { tvExtrasViewModel.setStudioMasterClarity(!audioState.studioMasterClarity) }
                        )
                    }
                    item {
                        val idx = clarityList.indexOf(audioState.clarityOutputPreset).coerceAtLeast(0)
                        TvStepperCard(
                            title = "Clarity Output Profile",
                            subtitle = audioState.clarityOutputPreset.description,
                            valueText = audioState.clarityOutputPreset.title,
                            icon = Icons.Rounded.Speaker,
                            onPrevious = {
                                val prev = clarityList[(idx - 1 + clarityList.size) % clarityList.size]
                                tvExtrasViewModel.setClarityOutputPreset(prev)
                            },
                            onNext = {
                                val next = clarityList[(idx + 1) % clarityList.size]
                                tvExtrasViewModel.setClarityOutputPreset(next)
                            }
                        )
                    }
                    item {
                        TvToggleCard(
                            title = "Dolby Surround Atmos",
                            subtitle = "Wide living-room surround soundstage for TV & Home Theater",
                            checked = audioState.dolbySurroundAtmos,
                            icon = Icons.Rounded.SurroundSound,
                            onToggle = { tvExtrasViewModel.setDolbySurroundAtmosState(!audioState.dolbySurroundAtmos, context) }
                        )
                    }
                    item {
                        TvToggleCard(
                            title = "3D Spatial Audio",
                            subtitle = audioState.spatialMode.description,
                            checked = audioState.spatialAudioEnabled,
                            icon = Icons.Rounded.SpatialAudio,
                            onToggle = { tvExtrasViewModel.setSpatialAudioEnabledState(!audioState.spatialAudioEnabled, context) }
                        )
                    }
                    item {
                        val idx = spatialList.indexOf(audioState.spatialMode).coerceAtLeast(0)
                        TvStepperCard(
                            title = "Spatial Audio Mode",
                            subtitle = audioState.spatialMode.description,
                            valueText = audioState.spatialMode.title,
                            icon = Icons.Rounded.Headphones,
                            onPrevious = {
                                val prev = spatialList[(idx - 1 + spatialList.size) % spatialList.size]
                                tvExtrasViewModel.setSpatialMode(prev)
                            },
                            onNext = {
                                val next = spatialList[(idx + 1) % spatialList.size]
                                tvExtrasViewModel.setSpatialMode(next)
                            }
                        )
                    }
                    item {
                        TvToggleCard(
                            title = "Studio Reverb",
                            subtitle = if (myplayerState.reverbEnabled) {
                                "Active preset: ${myplayerState.reverbPreset}"
                            } else {
                                "Add acoustic room & hall ambience to TV playback"
                            },
                            checked = myplayerState.reverbEnabled,
                            icon = Icons.Rounded.GraphicEq,
                            onToggle = {
                                myplayerState.reverbEnabled = !myplayerState.reverbEnabled
                                com.myplayer.app.ui.myplayer.MyPlayerAudioFxDspBridge.syncFromUiState(myplayerState)
                                myplayerState.saveAudioLabToPrefs()
                            }
                        )
                    }
                    if (myplayerState.reverbEnabled) {
                        item {
                            val reverbPresets = com.myplayer.app.ui.myplayer.MyPlayerReverbPreset.entries
                            val currentPreset = reverbPresets.firstOrNull {
                                it.label.equals(myplayerState.reverbPreset, ignoreCase = true)
                            } ?: com.myplayer.app.ui.myplayer.MyPlayerReverbPreset.ROOM
                            val idx = reverbPresets.indexOf(currentPreset).coerceAtLeast(0)
                            val applyPreset: (com.myplayer.app.ui.myplayer.MyPlayerReverbPreset) -> Unit = { preset ->
                                myplayerState.reverbPreset = preset.label
                                myplayerState.reverbMix = preset.mix
                                myplayerState.reverbRoomSize = preset.roomSize
                                myplayerState.reverbDamping = preset.damping
                                myplayerState.reverbWet = preset.wet
                                com.myplayer.app.ui.myplayer.MyPlayerAudioFxDspBridge.reverbDry = preset.dry
                                com.myplayer.app.ui.myplayer.MyPlayerAudioFxDspBridge.reverbWidth = preset.width
                                com.myplayer.app.ui.myplayer.MyPlayerAudioFxDspBridge.reverbPreDelayMs = preset.preDelayMs
                                com.myplayer.app.ui.myplayer.MyPlayerAudioFxDspBridge.reverbLowCutHz = preset.lowCutHz
                                com.myplayer.app.ui.myplayer.MyPlayerAudioFxDspBridge.saveFineTune(context)
                                com.myplayer.app.ui.myplayer.MyPlayerAudioFxDspBridge.syncFromUiState(myplayerState)
                                myplayerState.saveAudioLabToPrefs()
                            }
                            TvStepperCard(
                                title = "Reverb Preset",
                                subtitle = "Use D-Pad Left / Right to switch acoustic space",
                                valueText = currentPreset.label,
                                icon = Icons.Rounded.Tune,
                                onPrevious = {
                                    applyPreset(reverbPresets[(idx - 1 + reverbPresets.size) % reverbPresets.size])
                                },
                                onNext = {
                                    applyPreset(reverbPresets[(idx + 1) % reverbPresets.size])
                                }
                            )
                        }
                    }
                    item {
                        val idx = loudnessList.indexOf(audioState.loudnessMode).coerceAtLeast(0)
                        TvStepperCard(
                            title = "Loudness Normalization (ReplayGain)",
                            subtitle = audioState.loudnessMode.description,
                            valueText = audioState.loudnessMode.title,
                            icon = Icons.Rounded.GraphicEq,
                            onPrevious = {
                                val prev = loudnessList[(idx - 1 + loudnessList.size) % loudnessList.size]
                                tvExtrasViewModel.setLoudnessMode(prev)
                            },
                            onNext = {
                                val next = loudnessList[(idx + 1) % loudnessList.size]
                                tvExtrasViewModel.setLoudnessMode(next)
                            }
                        )
                    }
                    item {
                        TvToggleCard(
                            title = "DJ Crossfade / Crossmix",
                            subtitle = "Smooth dual-deck crossfade between consecutive tracks",
                            checked = audioState.crossfadeEnabled,
                            icon = Icons.Rounded.SwapHoriz,
                            onToggle = { tvExtrasViewModel.setCrossfade(!audioState.crossfadeEnabled, context = context) }
                        )
                    }
                    if (audioState.crossfadeEnabled) {
                        item {
                            TvStepperCard(
                                title = "Crossfade Duration",
                                subtitle = "Use D-Pad Left / Right to adjust fade seconds",
                                valueText = "${audioState.crossfadeSeconds}s",
                                icon = Icons.Rounded.Timer,
                                onPrevious = {
                                    tvExtrasViewModel.setCrossfade(true, (audioState.crossfadeSeconds - 1).coerceAtLeast(1), context)
                                },
                                onNext = {
                                    tvExtrasViewModel.setCrossfade(true, (audioState.crossfadeSeconds + 1).coerceAtMost(12), context)
                                }
                            )
                        }
                        item {
                            val idx = crossmixStyleList.indexOf(crossmixStyle).coerceAtLeast(0)
                            TvStepperCard(
                                title = "Crossmix Style",
                                subtitle = "D-Pad Left / Right to switch transition curve",
                                valueText = crossmixStyle.label,
                                icon = Icons.Rounded.Tune,
                                onPrevious = {
                                    crossmixStyle = crossmixStyleList[(idx - 1 + crossmixStyleList.size) % crossmixStyleList.size]
                                },
                                onNext = {
                                    crossmixStyle = crossmixStyleList[(idx + 1) % crossmixStyleList.size]
                                }
                            )
                        }
                    }
                    item {
                        TvToggleCard(
                            title = "Pro DJ AutoMix (BPM & Key)",
                            subtitle = "Automatically beat-match & phrase-align transitions on cue",
                            checked = audioState.autoMixProEnabled,
                            icon = Icons.Rounded.AutoAwesome,
                            onToggle = { tvExtrasViewModel.setAutoMixProEnabled(!audioState.autoMixProEnabled) }
                        )
                    }
                    item {
                        val usbSub = if (usbStatus.connected) {
                            val rateText = if (usbStatus.activeSampleRateHz > 0) "${usbStatus.activeSampleRateHz} Hz • " else ""
                            "USB DAC: ${usbStatus.deviceName ?: "Connected"} ($rateText${usbStatus.activeBitDepth}-bit • ${usbStatus.activeTier.label})"
                        } else {
                            "Connect a USB DAC for bit-perfect local playback & 96 kHz online upsampling"
                        }
                        TvToggleCard(
                            title = "Bit-Perfect USB DAC Output",
                            subtitle = usbSub,
                            checked = audioState.bitPerfectMode,
                            icon = Icons.Rounded.Usb,
                            onToggle = { tvExtrasViewModel.setBitPerfect(!audioState.bitPerfectMode) }
                        )
                    }
                    item {
                        TvToggleCard(
                            title = "Exclusive USB Hardware Control",
                            subtitle = "Allow direct AAudio Exclusive & usbdevfs hardware DAC access",
                            checked = audioState.usbExclusiveOutput,
                            icon = Icons.Rounded.Headphones,
                            onToggle = { tvExtrasViewModel.setUsbExclusive(!audioState.usbExclusiveOutput) }
                        )
                    }
                    item {
                        TvToggleCard(
                            title = "Autoplay Similar Radio",
                            subtitle = "Automatically queue matching tracks when playlist ends",
                            checked = autoplayEnabled,
                            icon = Icons.Rounded.Radio,
                            onToggle = { tvExtrasViewModel.setAutoplayEnabled(!autoplayEnabled) }
                        )
                    }
                }
            }

            // ── SECTION 1: 15-BAND EQ PRESETS + AUTOEQ DATABASE ──
            1 -> {
                val filteredAutoEq = remember(autoEqEntries, autoEqQuery) {
                    if (autoEqQuery.isBlank()) autoEqEntries.take(20)
                    else tvExtrasViewModel.autoEqManager.searchHeadphones(autoEqEntries, autoEqQuery, limit = 24)
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        TvToggleCard(
                            title = "15-Band Parametric Equalizer",
                            subtitle = "Active Preset: ${audioState.eqPreset.label} • Active AutoEq: ${OpenTuneUiPrefs.activeAutoEqModel}",
                            checked = audioState.eqEnabled,
                            icon = Icons.Rounded.Equalizer,
                            onToggle = { tvExtrasViewModel.setEqEnabled(!audioState.eqEnabled) }
                        )
                    }
                    item {
                        TvToggleCard(
                            title = "Auto Preamp (Anti-Clipping)",
                            subtitle = "Automatically attenuates headroom on positive EQ boosts to prevent distortion",
                            checked = myplayerState.autoPreamp,
                            icon = Icons.Rounded.GraphicEq,
                            onToggle = {
                                myplayerState.autoPreamp = !myplayerState.autoPreamp
                                bridge.syncFromUiState(myplayerState)
                                myplayerState.saveAudioLabToPrefs()
                            }
                        )
                    }
                    item {
                        val idx = eqPresetList.indexOf(audioState.eqPreset).coerceAtLeast(0)
                        TvStepperCard(
                            title = "15-Band EQ Preset",
                            subtitle = "D-Pad Left / Right to switch presets instantly",
                            valueText = audioState.eqPreset.label,
                            icon = Icons.Rounded.Tune,
                            onPrevious = {
                                val prev = eqPresetList[(idx - 1 + eqPresetList.size) % eqPresetList.size]
                                tvExtrasViewModel.setEqPreset(prev)
                            },
                            onNext = {
                                val next = eqPresetList[(idx + 1) % eqPresetList.size]
                                tvExtrasViewModel.setEqPreset(next)
                            }
                        )
                    }
                    item {
                        TvSectionHeader(
                            title = "AutoEq Headphone & Speaker Profiles (5,000+ Models)",
                            subtitle = autoEqStatus ?: "Search your headphone or soundbar model below"
                        )
                        OutlinedTextField(
                            value = autoEqQuery,
                            onValueChange = { autoEqQuery = it },
                            placeholder = { Text("Search e.g. Sony WH-1000XM5, Sennheiser, AirPods...") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {}),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (autoEqLoading && filteredAutoEq.isEmpty()) {
                        item {
                            Text("Loading AutoEq profiles...", color = Color.White.copy(alpha = 0.65f))
                        }
                    } else {
                        items(filteredAutoEq) { entry ->
                            val isSelected = OpenTuneUiPrefs.activeAutoEqModel == entry.name
                            TvFocusableSurface(
                                onClick = { tvExtrasViewModel.applyAutoEqProfile(context, entry) },
                                modifier = Modifier.fillMaxWidth(),
                                focusedScale = 1.02f,
                                containerColor = if (isSelected) TvAccentGreen.copy(alpha = 0.22f) else TvCardBg
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.Headphones,
                                        contentDescription = null,
                                        tint = if (isSelected) TvAccentGreen else Color.White.copy(alpha = 0.7f)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Measured by ${entry.source}", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                                    }
                                    Text(
                                        if (isSelected) "APPLIED" else "Apply",
                                        color = if (isSelected) TvAccentGreen else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── SECTION 2: SPONSORBLOCK & LAN DLNA CAST ──
            2 -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        TvSectionHeader(
                            title = "SponsorBlock Auto-Skip",
                            subtitle = "Automatically skip non-music intros, outros, and sponsor segments"
                        )
                    }
                    item {
                        TvToggleCard(
                            title = "Enable SponsorBlock",
                            subtitle = "Skips selected categories on YouTube music videos automatically",
                            checked = OpenTuneUiPrefs.sponsorBlockEnabled,
                            icon = Icons.Rounded.SkipNext,
                            onToggle = {
                                tvExtrasViewModel.toggleSponsorBlock(context, !OpenTuneUiPrefs.sponsorBlockEnabled)
                            }
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(SponsorBlockManager.DEFAULT_CATEGORIES.toList()) { cat ->
                                val enabled = cat in OpenTuneUiPrefs.sponsorBlockCategories
                                TvActionChip(
                                    label = cat.replace("_", " ").uppercase(),
                                    icon = if (enabled) Icons.Rounded.Check else Icons.Rounded.Close,
                                    selected = enabled,
                                    accentColor = TvAccentGreen,
                                    onClick = { tvExtrasViewModel.toggleSponsorBlockCategory(context, cat) }
                                )
                            }
                        }
                    }
                    item {
                        Spacer(Modifier.height(10.dp))
                        TvSectionHeader(
                            title = "LAN Speaker Cast (DLNA / UPnP)",
                            subtitle = castStatusMsg ?: "Stream current TV audio to Wi-Fi speakers or AV receivers",
                            trailing = {
                                TvActionChip(
                                    label = if (isScanningCast) "Scanning..." else "Scan Speakers",
                                    icon = Icons.Rounded.Radar,
                                    selected = true,
                                    accentColor = TvAccentBlue,
                                    onClick = { tvExtrasViewModel.discoverCastSpeakers() }
                                )
                            }
                        )
                    }
                    if (castDevices.isEmpty()) {
                        item {
                            Text(
                                "Press Scan Speakers to discover DLNA/UPnP receivers on your Wi-Fi network.",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        items(castDevices) { dev ->
                            val isActive = activeCast?.id == dev.id
                            TvFocusableSurface(
                                onClick = { tvExtrasViewModel.castCurrentTrack(dev) },
                                modifier = Modifier.fillMaxWidth(),
                                focusedScale = 1.02f,
                                containerColor = if (isActive) TvAccentBlue.copy(alpha = 0.25f) else TvCardBg
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.SpeakerGroup, contentDescription = null, tint = Color.White)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dev.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("${dev.protocol} • ${dev.host}:${dev.port}", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                                    }
                                    Text(
                                        if (isActive) "CASTING" else "Cast Track",
                                        color = if (isActive) TvAccentGreen else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── SECTION 3: SYNCPLAY / LISTEN TOGETHER & UPDATES ──
            3 -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        TvSectionHeader(
                            title = "SyncPlay (Multi-Room Wi-Fi Sync)",
                            subtitle = "Host or join synchronized playback across your TV and phones on the same Wi-Fi"
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TvActionChip(
                                label = "Host LAN Room",
                                icon = Icons.Rounded.Hub,
                                selected = syncLanState.connectionState == SyncConnectionState.CONNECTED,
                                accentColor = TvAccentPurple,
                                onClick = { syncPlayViewModel.createRoom("MyPlayer TV") }
                            )
                            TvActionChip(
                                label = "Join Nearby Room",
                                icon = Icons.Rounded.WifiFind,
                                accentColor = TvAccentBlue,
                                onClick = { syncPlayViewModel.joinNearbyRoom() }
                            )
                            if (syncLanState.connectionState != SyncConnectionState.IDLE) {
                                TvActionChip(
                                    label = "Leave LAN Room",
                                    icon = Icons.Rounded.ExitToApp,
                                    accentColor = TvAccentPink,
                                    onClick = { syncPlayViewModel.leaveRoom() }
                                )
                            }
                        }
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(TvCardBg)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "LAN Sync Status: ${syncLanState.connectionState} • IP: ${syncLanState.localIpAddress ?: "Detecting..."} • Connected Devices: ${syncLanState.devices.size}",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )
                        }
                    }
                    item {
                        Spacer(Modifier.height(6.dp))
                        TvSectionHeader(
                            title = "Online Listen Together (Meld Room)",
                            subtitle = "Create a shareable room code so friends can listen live with your TV"
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TvActionChip(
                                label = "Create Online Room",
                                icon = Icons.Rounded.Public,
                                selected = listenTogetherState.connectionState == LtConnectionState.CONNECTED,
                                accentColor = TvAccentGreen,
                                onClick = { syncPlayViewModel.createOnlineRoom("MyPlayer TV") }
                            )
                            if (listenTogetherState.connectionState != LtConnectionState.IDLE) {
                                TvActionChip(
                                    label = "Leave Online Room",
                                    icon = Icons.Rounded.ExitToApp,
                                    accentColor = TvAccentPink,
                                    onClick = { syncPlayViewModel.leaveOnlineRoom() }
                                )
                            }
                        }
                    }
                    if (listenTogetherState.roomCode.isNotBlank() || listenTogetherState.connectionState != LtConnectionState.IDLE) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(TvAccentGreen.copy(alpha = 0.16f))
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "Room Code: ${listenTogetherState.roomCode.ifBlank { "Connecting..." }} • Status: ${listenTogetherState.connectionState} • Listeners: ${listenTogetherState.users.size}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                    item {
                        Spacer(Modifier.height(8.dp))
                        TvSectionHeader(
                            title = "App Updates",
                            subtitle = "Check GitHub releases for the latest MyPlayer TV build"
                        )
                    }
                    item {
                        val statusText = when (val u = updateState) {
                            is ManualUpdateState.Idle -> "Press to check for new MyPlayer updates"
                            is ManualUpdateState.Checking -> "Checking for updates..."
                            is ManualUpdateState.UpToDate -> "You are running the latest version!"
                            is ManualUpdateState.Available -> "Update Available: v${u.updateInfo.versionName}"
                            is ManualUpdateState.NoInternet -> u.message
                            is ManualUpdateState.Error -> u.message
                        }
                        TvFocusableSurface(
                            onClick = { settingsViewModel.checkForUpdates() },
                            modifier = Modifier.fillMaxWidth(),
                            focusedScale = 1.02f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = TvAccentAmber)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Check for Updates", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(statusText, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                                }
                                Text("Check", color = TvAccentAmber, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // ── SECTION 4: 8D / 16D PER-FREQUENCY SPLIT & 3D SIMS STAGE ──
            4 -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        TvSectionHeader(
                            title = "8D / 16D Multi-Band Spatial Orbit",
                            subtitle = "Independent Bass, Vocals & Treble 3D panning, speed & angle on D-Pad",
                            trailing = {
                                TvActionChip(
                                    label = "Reset 8D / 16D",
                                    icon = Icons.Rounded.Refresh,
                                    accentColor = TvAccentPink,
                                    onClick = {
                                        orbitMode = com.myplayer.app.myplayerfx.audio.SpatialOrbitMode.OFF
                                        orbitSpeedHz = 0.12f
                                        orbitDepth = 0.85f
                                        lowOrbitDepth = 0.22f
                                        lowOrbitSpeedHz = 0.06f
                                        lowOrbitAngleDeg = 0f
                                        midOrbitDepth = 0.85f
                                        midOrbitSpeedHz = 0.12f
                                        midOrbitAngleDeg = 0f
                                        highOrbitDepth = 0.85f
                                        highOrbitSpeedHz = -0.16f
                                        highOrbitAngleDeg = 120f
                                        soundstageWidth = 1.0f
                                        headphoneSurroundPlus = false
                                        band1SubDepth = 0.55f; band1SubSpeedHz = 0.05f; band1SubAngleDeg = 0f
                                        band2BassDepth = 0.75f; band2BassSpeedHz = -0.09f; band2BassAngleDeg = 72f
                                        band3MidDepth = 0.88f; band3MidSpeedHz = 0.13f; band3MidAngleDeg = 144f
                                        band4PresenceDepth = 0.92f; band4PresenceSpeedHz = -0.18f; band4PresenceAngleDeg = 216f
                                        band5AirDepth = 0.95f; band5AirSpeedHz = 0.24f; band5AirAngleDeg = 288f
                                    }
                                )
                            }
                        )
                    }
                    item {
                        val idx = orbitModeList.indexOf(orbitMode).coerceAtLeast(0)
                        TvStepperCard(
                            title = "Spatial Orbit Mode",
                            subtitle = "Switch between Off, 8D Audio, 16D Split, or 5-Band Split",
                            valueText = orbitMode.label,
                            icon = Icons.Rounded.SpatialAudio,
                            onPrevious = { orbitMode = orbitModeList[(idx - 1 + orbitModeList.size) % orbitModeList.size] },
                            onNext = { orbitMode = orbitModeList[(idx + 1) % orbitModeList.size] }
                        )
                    }
                    if (orbitMode != com.myplayer.app.myplayerfx.audio.SpatialOrbitMode.OFF) {
                        item {
                            TvStepperCard(
                                title = "Global Orbit Speed",
                                subtitle = "Master 8D/16D orbit rate (Hz)",
                                valueText = "${"%.2f".format(orbitSpeedHz)} Hz",
                                icon = Icons.Rounded.Speed,
                                onPrevious = { orbitSpeedHz = (orbitSpeedHz - 0.02f).coerceIn(0.04f, 0.40f) },
                                onNext = { orbitSpeedHz = (orbitSpeedHz + 0.02f).coerceIn(0.04f, 0.40f) }
                            )
                        }
                        item {
                            TvStepperCard(
                                title = "Global 3D Orbit Depth",
                                subtitle = "Spatial panning width & head-shadow intensity",
                                valueText = "${(orbitDepth * 100).toInt()}%",
                                icon = Icons.Rounded.GraphicEq,
                                onPrevious = { orbitDepth = (orbitDepth - 0.05f).coerceIn(0f, 1f) },
                                onNext = { orbitDepth = (orbitDepth + 0.05f).coerceIn(0f, 1f) }
                            )
                        }
                    }
                    if (orbitMode == com.myplayer.app.myplayerfx.audio.SpatialOrbitMode.MODE_16D) {
                        item {
                            Tv16dBandSteppers(
                                bandTitle = "Low Frequency (Bass)",
                                depth = lowOrbitDepth,
                                onDepth = { lowOrbitDepth = it },
                                speedHz = lowOrbitSpeedHz,
                                onSpeed = { lowOrbitSpeedHz = it },
                                angleDeg = lowOrbitAngleDeg,
                                onAngle = { lowOrbitAngleDeg = it }
                            )
                        }
                        item {
                            Tv16dBandSteppers(
                                bandTitle = "Mid Frequency (Vocals)",
                                depth = midOrbitDepth,
                                onDepth = { midOrbitDepth = it },
                                speedHz = midOrbitSpeedHz,
                                onSpeed = { midOrbitSpeedHz = it },
                                angleDeg = midOrbitAngleDeg,
                                onAngle = { midOrbitAngleDeg = it }
                            )
                        }
                        item {
                            Tv16dBandSteppers(
                                bandTitle = "High Frequency (Treble)",
                                depth = highOrbitDepth,
                                onDepth = { highOrbitDepth = it },
                                speedHz = highOrbitSpeedHz,
                                onSpeed = { highOrbitSpeedHz = it },
                                angleDeg = highOrbitAngleDeg,
                                onAngle = { highOrbitAngleDeg = it }
                            )
                        }
                    }
                    if (orbitMode == com.myplayer.app.myplayerfx.audio.SpatialOrbitMode.MODE_5BAND_SPLIT) {
                        item {
                            Tv16dBandSteppers(
                                bandTitle = "Band 1: Sub-Bass (20–40 Hz)",
                                depth = band1SubDepth, onDepth = { band1SubDepth = it },
                                speedHz = band1SubSpeedHz, onSpeed = { band1SubSpeedHz = it },
                                angleDeg = band1SubAngleDeg, onAngle = { band1SubAngleDeg = it }
                            )
                        }
                        item {
                            Tv16dBandSteppers(
                                bandTitle = "Band 2: Punch Bass (60–150 Hz)",
                                depth = band2BassDepth, onDepth = { band2BassDepth = it },
                                speedHz = band2BassSpeedHz, onSpeed = { band2BassSpeedHz = it },
                                angleDeg = band2BassAngleDeg, onAngle = { band2BassAngleDeg = it }
                            )
                        }
                        item {
                            Tv16dBandSteppers(
                                bandTitle = "Band 3: Mids & Vocals (150–2kHz)",
                                depth = band3MidDepth, onDepth = { band3MidDepth = it },
                                speedHz = band3MidSpeedHz, onSpeed = { band3MidSpeedHz = it },
                                angleDeg = band3MidAngleDeg, onAngle = { band3MidAngleDeg = it }
                            )
                        }
                        item {
                            Tv16dBandSteppers(
                                bandTitle = "Band 4: Presence (2k–8kHz)",
                                depth = band4PresenceDepth, onDepth = { band4PresenceDepth = it },
                                speedHz = band4PresenceSpeedHz, onSpeed = { band4PresenceSpeedHz = it },
                                angleDeg = band4PresenceAngleDeg, onAngle = { band4PresenceAngleDeg = it }
                            )
                        }
                        item {
                            Tv16dBandSteppers(
                                bandTitle = "Band 5: Air & Brilliance (8k–16kHz)",
                                depth = band5AirDepth, onDepth = { band5AirDepth = it },
                                speedHz = band5AirSpeedHz, onSpeed = { band5AirSpeedHz = it },
                                angleDeg = band5AirAngleDeg, onAngle = { band5AirAngleDeg = it }
                            )
                        }
                    }
                    item {
                        val widthPct = (soundstageWidth * 100f).toInt()
                        val widthPreset = when {
                            widthPct <= 105 -> "Normal"
                            widthPct <= 145 -> "Wide"
                            widthPct <= 185 -> "Concert"
                            else -> "Ultra Wide"
                        }
                        TvStepperCard(
                            title = "Master Soundstage Widener",
                            subtitle = "Mid/Side + Haas binaural expansion (100%–220%)",
                            valueText = "$widthPct% ($widthPreset)",
                            icon = Icons.Rounded.SurroundSound,
                            onPrevious = { soundstageWidth = (soundstageWidth - 0.10f).coerceIn(1.0f, 2.2f) },
                            onNext = { soundstageWidth = (soundstageWidth + 0.10f).coerceIn(1.0f, 2.2f) }
                        )
                    }
                    item {
                        TvToggleCard(
                            title = "Headphone Surround+",
                            subtitle = "Out-of-head binaural early reflections",
                            checked = headphoneSurroundPlus,
                            icon = Icons.Rounded.Headphones,
                            onToggle = { headphoneSurroundPlus = !headphoneSurroundPlus }
                        )
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        TvSectionHeader(
                            title = "3D Sims / Stage Room Simulator",
                            subtitle = "Virtual acoustic room HRTF placement & reflections",
                            trailing = {
                                TvActionChip(
                                    label = "Reset 3D Stage",
                                    icon = Icons.Rounded.Refresh,
                                    accentColor = TvAccentPurple,
                                    onClick = {
                                        bridge.updateStage(context) { cur ->
                                            com.myplayer.app.myplayerfx.stage.StageSettings(
                                                enabled = cur.enabled,
                                                outputKinds = cur.outputKinds
                                            )
                                        }
                                    }
                                )
                            }
                        )
                    }
                    item {
                        TvToggleCard(
                            title = "3D Stage Room Engine",
                            subtitle = if (stageState.enabled) "Active preset: ${stagePresets.firstOrNull { it.id == stageState.presetId }?.name ?: "Custom"}" else "Place vocals, instruments & subs in a 3D acoustic room",
                            checked = stageState.enabled,
                            icon = Icons.Rounded.SpeakerGroup,
                            onToggle = { bridge.updateStage(context) { it.copy(enabled = !it.enabled) } }
                        )
                    }
                    if (stageState.enabled) {
                        item {
                            val pIdx = stagePresets.indexOfFirst { it.id == stageState.presetId }.coerceAtLeast(0)
                            val curPreset = stagePresets[pIdx]
                            val applyStagePreset: (com.myplayer.app.myplayerfx.stage.StagePresets.Preset) -> Unit = { p ->
                                bridge.updateStage(context) {
                                    it.copy(
                                        presetId = p.id,
                                        objects = p.objects,
                                        listener = p.listener,
                                        roomSize = p.roomSize,
                                        walls = p.walls,
                                        roomAmount = p.roomAmount
                                    )
                                }
                            }
                            TvStepperCard(
                                title = "Stage Room Preset",
                                subtitle = "D-Pad Left / Right to switch acoustic room",
                                valueText = curPreset.name,
                                icon = Icons.Rounded.Tune,
                                onPrevious = { applyStagePreset(stagePresets[(pIdx - 1 + stagePresets.size) % stagePresets.size]) },
                                onNext = { applyStagePreset(stagePresets[(pIdx + 1) % stagePresets.size]) }
                            )
                        }
                        item {
                            val wIdx = stageWalls.indexOf(stageState.walls).coerceAtLeast(0)
                            TvStepperCard(
                                title = "Room Wall Material",
                                subtitle = "Controls acoustic absorption & reflection damping",
                                valueText = stageState.walls.name,
                                icon = Icons.Rounded.Home,
                                onPrevious = { bridge.updateStage(context) { it.copy(walls = stageWalls[(wIdx - 1 + stageWalls.size) % stageWalls.size]) } },
                                onNext = { bridge.updateStage(context) { it.copy(walls = stageWalls[(wIdx + 1) % stageWalls.size]) } }
                            )
                        }
                        item {
                            TvStepperCard(
                                title = "Stage Room Size",
                                subtitle = "Scale room from intimate studio to concert hall",
                                valueText = "${(stageState.roomSize * 100).toInt()}%",
                                icon = Icons.Rounded.AspectRatio,
                                onPrevious = { bridge.updateStage(context) { it.copy(roomSize = (it.roomSize - 0.08f).coerceIn(0f, 1f)) } },
                                onNext = { bridge.updateStage(context) { it.copy(roomSize = (it.roomSize + 0.08f).coerceIn(0f, 1f)) } }
                            )
                        }
                        item {
                            val sIdx = stageSpeakers.indexOf(stageState.onSpeakers).coerceAtLeast(0)
                            TvStepperCard(
                                title = "Speaker Output Behavior",
                                subtitle = "How 3D Stage adapts when playing over TV speakers",
                                valueText = stageState.onSpeakers.name,
                                icon = Icons.Rounded.Speaker,
                                onPrevious = { bridge.updateStage(context) { it.copy(onSpeakers = stageSpeakers[(sIdx - 1 + stageSpeakers.size) % stageSpeakers.size]) } },
                                onNext = { bridge.updateStage(context) { it.copy(onSpeakers = stageSpeakers[(sIdx + 1) % stageSpeakers.size]) } }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Tv16dBandSteppers(
    bandTitle: String,
    depth: Float,
    onDepth: (Float) -> Unit,
    speedHz: Float,
    onSpeed: (Float) -> Unit,
    angleDeg: Float,
    onAngle: (Float) -> Unit
) {
    val dirLabel = when {
        speedHz > 0.01f -> "CW"
        speedHz < -0.01f -> "CCW"
        else -> "Fixed"
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(bandTitle, color = TvAccentGreen, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        TvStepperCard(
            title = "$bandTitle — Depth",
            subtitle = "Orbit panning width for this band",
            valueText = "${(depth * 100).toInt()}%",
            icon = Icons.Rounded.GraphicEq,
            onPrevious = { onDepth((depth - 0.05f).coerceIn(0f, 1f)) },
            onNext = { onDepth((depth + 0.05f).coerceIn(0f, 1f)) }
        )
        TvStepperCard(
            title = "$bandTitle — Rotation Speed",
            subtitle = "Negative = CCW, 0.00 = Fixed, Positive = CW",
            valueText = "${"%.2f".format(speedHz)} Hz ($dirLabel)",
            icon = Icons.Rounded.Speed,
            onPrevious = { onSpeed((speedHz - 0.04f).coerceIn(-0.40f, 0.40f)) },
            onNext = { onSpeed((speedHz + 0.04f).coerceIn(-0.40f, 0.40f)) }
        )
        TvStepperCard(
            title = "$bandTitle — Angle Position",
            subtitle = "Initial azimuth angle (-180° to +180°)",
            valueText = "${angleDeg.toInt()}°",
            icon = Icons.Rounded.SpatialAudio,
            onPrevious = { onAngle((angleDeg - 15f).coerceIn(-180f, 180f)) },
            onNext = { onAngle((angleDeg + 15f).coerceIn(-180f, 180f)) }
        )
    }
}
