package com.shaalevikas.app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.app.domain.model.Pledge
import com.shaalevikas.app.domain.model.School
import com.shaalevikas.app.domain.model.UserProfile
import com.shaalevikas.app.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ProfileUiState(
    val profile: UserProfile? = null,
    val supportedSchools: List<School> = emptyList(),
    val pledges: List<Pledge> = emptyList()
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    communityRepository: CommunityRepository
) : ViewModel() {
    val uiState: StateFlow<ProfileUiState> = combine(
        communityRepository.profile,
        communityRepository.schools,
        communityRepository.pledges
    ) { profile, schools, pledges ->
        ProfileUiState(
            profile = profile,
            supportedSchools = schools.filter { profile.supportedSchoolIds.contains(it.id) },
            pledges = pledges.filter { it.supporterName == profile.name }.sortedByDescending { it.timestamp }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )
}
