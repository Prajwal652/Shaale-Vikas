package com.shaalevikas.app.presentation.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.app.domain.model.Comment
import com.shaalevikas.app.domain.model.Pledge
import com.shaalevikas.app.domain.model.ProgressUpdate
import com.shaalevikas.app.domain.model.SchoolNeed
import com.shaalevikas.app.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CommunityFeedUiState(
    val needs: List<SchoolNeed> = emptyList(),
    val pledges: List<Pledge> = emptyList(),
    val updates: List<ProgressUpdate> = emptyList(),
    val comments: List<Comment> = emptyList()
)

@HiltViewModel
class CommunityFeedViewModel @Inject constructor(
    communityRepository: CommunityRepository
) : ViewModel() {
    val uiState: StateFlow<CommunityFeedUiState> = combine(
        communityRepository.needs,
        communityRepository.pledges,
        communityRepository.updates,
        communityRepository.comments
    ) { needs, pledges, updates, comments ->
        CommunityFeedUiState(
            needs = needs,
            pledges = pledges.sortedByDescending { it.timestamp },
            updates = updates.sortedByDescending { it.timestamp },
            comments = comments.sortedByDescending { it.timestamp }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CommunityFeedUiState()
    )
}
