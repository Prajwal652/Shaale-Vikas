package com.shaalevikas.app.presentation.need

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.app.domain.model.AppSettings
import com.shaalevikas.app.domain.model.Comment
import com.shaalevikas.app.domain.model.Pledge
import com.shaalevikas.app.domain.model.PledgeType
import com.shaalevikas.app.domain.model.ProgressUpdate
import com.shaalevikas.app.domain.model.School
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

data class NeedDetailsUiState(
    val settings: AppSettings = AppSettings(),
    val need: SchoolNeed? = null,
    val school: School? = null,
    val pledges: List<Pledge> = emptyList(),
    val updates: List<ProgressUpdate> = emptyList(),
    val comments: List<Comment> = emptyList(),
    val missing: Boolean = false
)

@HiltViewModel
class NeedDetailsViewModel @Inject constructor(
    private val communityRepository: CommunityRepository,
    settingsRepository: SettingsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val needId: String = checkNotNull(savedStateHandle["needId"])

    private data class NeedContent(
        val needs: List<SchoolNeed>,
        val schools: List<School>,
        val pledges: List<Pledge>,
        val updates: List<ProgressUpdate>,
        val comments: List<Comment>
    )

    private val content = combine(
        communityRepository.needs,
        communityRepository.schools,
        communityRepository.pledges,
        communityRepository.updates,
        communityRepository.comments
    ) { needs, schools, pledges, updates, comments ->
        NeedContent(needs, schools, pledges, updates, comments)
    }

    val uiState: StateFlow<NeedDetailsUiState> = combine(
        settingsRepository.settings,
        content
    ) { settings, content ->
        val needs = content.needs
        val schools = content.schools
        val pledges = content.pledges
        val updates = content.updates
        val comments = content.comments
        val need = needs.firstOrNull { it.id == needId }
        NeedDetailsUiState(
            settings = settings,
            need = need,
            school = need?.let { item -> schools.firstOrNull { it.id == item.schoolId } },
            pledges = pledges.filter { it.needId == needId }.sortedByDescending { it.timestamp },
            updates = updates.filter { it.needId == needId }.sortedByDescending { it.timestamp },
            comments = comments.filter { it.needId == needId }.sortedByDescending { it.timestamp },
            missing = need == null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NeedDetailsUiState()
    )

    fun pledge(type: PledgeType, amount: Long, note: String) {
        viewModelScope.launch {
            communityRepository.pledgeSupport(needId, type, amount, note)
        }
    }

    fun addComment(message: String) {
        viewModelScope.launch {
            communityRepository.addComment(needId, message)
        }
    }

    fun deleteNeed(onDeleted: () -> Unit) {
        viewModelScope.launch {
            communityRepository.deleteNeed(needId)
            onDeleted()
        }
    }
}
