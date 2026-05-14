package com.shaalevikas.app.presentation.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.app.domain.model.AppSettings
import com.shaalevikas.app.domain.model.NeedStatus
import com.shaalevikas.app.domain.model.ProgressUpdate
import com.shaalevikas.app.domain.model.SchoolNeed
import com.shaalevikas.app.domain.repository.CommunityRepository
import com.shaalevikas.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProgressTrackingUiState(
    val settings: AppSettings = AppSettings(),
    val needs: List<SchoolNeed> = emptyList(),
    val updates: List<ProgressUpdate> = emptyList()
)

@HiltViewModel
class ProgressTrackingViewModel @Inject constructor(
    private val communityRepository: CommunityRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {
    val uiState: StateFlow<ProgressTrackingUiState> = combine(
        settingsRepository.settings,
        combine(communityRepository.needs, communityRepository.updates) { needs, updates -> needs to updates }
    ) { settings, pair ->
        val (needs, updates) = pair
        ProgressTrackingUiState(
            settings = settings,
            needs = needs.sortedByDescending { it.timestamp },
            updates = updates.sortedByDescending { it.timestamp }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProgressTrackingUiState()
    )

    fun updateProgress(needId: String, collectedAmount: Long, status: NeedStatus, afterImage: String?) {
        viewModelScope.launch {
            communityRepository.updateNeedProgress(needId, collectedAmount, status, afterImage)
        }
    }
}
