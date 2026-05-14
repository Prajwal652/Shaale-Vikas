package com.shaalevikas.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.app.domain.model.AppSettings
import com.shaalevikas.app.domain.model.DashboardStats
import com.shaalevikas.app.domain.model.NeedStatus
import com.shaalevikas.app.domain.model.PriorityLevel
import com.shaalevikas.app.domain.model.ProgressUpdate
import com.shaalevikas.app.domain.model.School
import com.shaalevikas.app.domain.model.SchoolNeed
import com.shaalevikas.app.domain.model.Pledge
import com.shaalevikas.app.domain.model.UserProfile
import com.shaalevikas.app.domain.repository.CommunityRepository
import com.shaalevikas.app.domain.repository.SettingsRepository
import com.shaalevikas.app.domain.usecase.BuildDashboardStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val settings: AppSettings = AppSettings(),
    val profile: UserProfile? = null,
    val schools: List<School> = emptyList(),
    val selectedSchool: School? = null,
    val needs: List<SchoolNeed> = emptyList(),
    val urgentNeeds: List<SchoolNeed> = emptyList(),
    val highlights: List<SchoolNeed> = emptyList(),
    val updates: List<ProgressUpdate> = emptyList(),
    val stats: DashboardStats = DashboardStats(0, 0, 0, 0, 0, 0, 0)
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val buildDashboardStats: BuildDashboardStatsUseCase,
    communityRepository: CommunityRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {
    private data class HomeContent(
        val profile: UserProfile,
        val schools: List<School>,
        val needs: List<SchoolNeed>,
        val pledges: List<Pledge>,
        val updates: List<ProgressUpdate>
    )

    private val content = combine(
        communityRepository.profile,
        communityRepository.schools,
        communityRepository.needs,
        communityRepository.pledges,
        communityRepository.updates
    ) { profile, schools, needs, pledges, updates ->
        HomeContent(profile, schools, needs, pledges, updates)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.settings,
        content
    ) { settings, content ->
        val profile = content.profile
        val schools = content.schools
        val needs = content.needs
        val pledges = content.pledges
        val updates = content.updates
        val selectedSchool = schools.firstOrNull { it.id == settings.selectedSchoolId }
        val schoolNeeds = needs.filter { it.schoolId == settings.selectedSchoolId || profile.supportedSchoolIds.contains(it.schoolId) }
        HomeUiState(
            settings = settings,
            profile = profile,
            schools = schools,
            selectedSchool = selectedSchool,
            needs = schoolNeeds,
            urgentNeeds = schoolNeeds
                .filter { it.status != NeedStatus.COMPLETED && it.priority in listOf(PriorityLevel.URGENT, PriorityLevel.HIGH) }
                .sortedWith(compareByDescending<SchoolNeed> { it.priority.weight }.thenBy { it.progress })
                .take(4),
            highlights = schoolNeeds.sortedByDescending { it.progress }.take(3),
            updates = updates.filter { update -> schoolNeeds.any { it.id == update.needId } }
                .sortedByDescending { it.timestamp }
                .take(5),
            stats = buildDashboardStats(schoolNeeds, pledges.filter { pledge -> schoolNeeds.any { it.id == pledge.needId } }, schools)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )
}
