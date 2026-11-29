package com.nigutu.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nigutu.app.domain.repository.MusicRepository
import com.nigutu.app.domain.repository.SettingsRepository
import com.nigutu.app.domain.repository.ThemeMode
import com.nigutu.app.domain.repository.UserSettings
import com.nigutu.app.playback.EqualizerController
import com.nigutu.app.playback.EqualizerState
import com.nigutu.app.playback.PlayerController
import com.nigutu.app.playback.PlayerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val musicRepository: MusicRepository,
    private val equalizerController: EqualizerController,
    private val playerController: PlayerController,
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings(),
    )

    val equalizer: StateFlow<EqualizerState> = equalizerController.state
    val playerState: StateFlow<PlayerUiState> = playerController.state

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun rescanLibrary() {
        viewModelScope.launch { musicRepository.refresh() }
    }

    fun setEqualizerEnabled(enabled: Boolean) = equalizerController.setEnabled(enabled)
    fun applyPreset(index: Short) = equalizerController.applyPreset(index)
    fun setBandLevel(index: Short, levelMb: Short) = equalizerController.setBandLevel(index, levelMb)
    fun setBassBoost(strength: Int) = equalizerController.setBassBoost(strength)
    fun setSleepTimer(minutes: Int?) = playerController.setSleepTimer(minutes)
    fun setSpeed(speed: Float) = playerController.setSpeed(speed)
}
