package com.shaalevikas.app.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.app.domain.model.AppNotification
import com.shaalevikas.app.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationsUiState(
    val notifications: List<AppNotification> = emptyList(),
    val unreadCount: Int = 0
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val communityRepository: CommunityRepository
) : ViewModel() {
    val uiState: StateFlow<NotificationsUiState> = communityRepository.notifications
        .map { notifications ->
            val sorted = notifications.sortedByDescending { it.timestamp }
            NotificationsUiState(
                notifications = sorted,
                unreadCount = sorted.count { !it.read }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NotificationsUiState()
        )

    fun markRead(id: String) {
        viewModelScope.launch { communityRepository.markNotificationRead(id) }
    }

    fun markAllRead() {
        viewModelScope.launch { communityRepository.markAllNotificationsRead() }
    }
}
