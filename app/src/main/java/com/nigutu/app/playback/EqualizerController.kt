package com.nigutu.app.playback

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class EqualizerBand(
    val index: Short,
    val centerFrequencyHz: Int,
    val minLevelMb: Short,
    val maxLevelMb: Short,
    val levelMb: Short,
)

data class EqualizerState(
    val supported: Boolean = false,
    val enabled: Boolean = false,
    val presetName: String = "Flat",
    val presets: List<String> = emptyList(),
    val bands: List<EqualizerBand> = emptyList(),
    val bassBoostStrength: Int = 0,
) {
    val bassBoostSupported: Boolean get() = supported
}

/**
 * Applies real platform audio effects to the ExoPlayer audio session. Everything is guarded:
 * devices without an equalizer simply report [EqualizerState.supported] = false.
 */
@Singleton
class EqualizerController @Inject constructor() {

    private val _state = MutableStateFlow(EqualizerState())
    val state: StateFlow<EqualizerState> = _state.asStateFlow()

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var sessionId: Int = -1

    fun attach(audioSessionId: Int) {
        if (audioSessionId == -1 || audioSessionId == sessionId) return
        detach()
        sessionId = audioSessionId
        runCatching {
            val eq = Equalizer(0, audioSessionId).apply { enabled = false }
            val presetNames = (0 until eq.numberOfPresets.toInt()).map { eq.getPresetName(it.toShort()) }
            val range = eq.bandLevelRange
            val bands = (0 until eq.numberOfBands.toInt()).map { band ->
                val index = band.toShort()
                EqualizerBand(
                    index = index,
                    centerFrequencyHz = eq.getCenterFreq(index) / 1000,
                    minLevelMb = range[0],
                    maxLevelMb = range[1],
                    levelMb = eq.getBandLevel(index),
                )
            }
            equalizer = eq
            _state.value = EqualizerState(
                supported = true,
                enabled = false,
                presetName = presetNames.firstOrNull() ?: "Custom",
                presets = presetNames,
                bands = bands,
            )
        }.onFailure {
            equalizer = null
            _state.value = EqualizerState(supported = false)
        }
        runCatching {
            bassBoost = BassBoost(0, audioSessionId).apply { enabled = false }
        }.onFailure { bassBoost = null }
    }

    fun detach() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
        sessionId = -1
        _state.value = EqualizerState()
    }

    fun setEnabled(enabled: Boolean) {
        val eq = equalizer ?: return
        runCatching {
            eq.enabled = enabled
            bassBoost?.enabled = enabled && _state.value.bassBoostStrength > 0
        }
        _state.value = _state.value.copy(enabled = enabled)
    }

    fun applyPreset(presetIndex: Short) {
        val eq = equalizer ?: return
        runCatching {
            eq.usePreset(presetIndex)
            _state.value = _state.value.copy(
                presetName = eq.getPresetName(presetIndex),
                bands = _state.value.bands.map { band ->
                    band.copy(levelMb = eq.getBandLevel(band.index))
                },
            )
        }
    }

    fun setBandLevel(bandIndex: Short, levelMb: Short) {
        val eq = equalizer ?: return
        runCatching {
            val clamped = levelMb.coerceIn(eq.bandLevelRange[0], eq.bandLevelRange[1])
            eq.setBandLevel(bandIndex, clamped)
            _state.value = _state.value.copy(
                presetName = "Custom",
                bands = _state.value.bands.map { band ->
                    if (band.index == bandIndex) band.copy(levelMb = clamped) else band
                },
            )
        }
    }

    fun setBassBoost(strength: Int) {
        val boost = bassBoost ?: return
        val clamped = strength.coerceIn(0, 1000)
        runCatching {
            boost.setStrength(clamped.toShort())
            boost.enabled = _state.value.enabled && clamped > 0
        }
        _state.value = _state.value.copy(bassBoostStrength = clamped)
    }
}
