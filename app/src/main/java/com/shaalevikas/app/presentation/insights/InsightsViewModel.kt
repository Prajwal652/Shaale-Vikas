package com.shaalevikas.app.presentation.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.app.domain.model.ManualInsight
import com.shaalevikas.app.domain.repository.ManualInsightsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class InsightsUiState(
    val insights: List<ManualInsight> = emptyList()
)

@HiltViewModel
class InsightsViewModel @Inject constructor(
    repository: ManualInsightsRepository
) : ViewModel() {
    val uiState: StateFlow<InsightsUiState> = repository.insights
        .map { InsightsUiState(it.sortedByDescending { insight -> insight.priorityScore }) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = InsightsUiState()
        )
}
