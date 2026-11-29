package com.nigutu.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nigutu.app.domain.repository.MusicRepository
import com.nigutu.app.domain.repository.SettingsRepository
import com.nigutu.app.domain.repository.ThemeMode
import com.nigutu.app.domain.repository.UserSettings
import com.nigutu.app.playback.PlayerController
import com.nigutu.app.playback.PlayerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val settingsRepository: SettingsRepository,
    playerController: PlayerController,
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings(),
    )

    val playerState: StateFlow<PlayerUiState> = playerController.state

    fun onLibraryAccessGranted() {
        viewModelScope.launch { musicRepository.refresh() }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }
}
