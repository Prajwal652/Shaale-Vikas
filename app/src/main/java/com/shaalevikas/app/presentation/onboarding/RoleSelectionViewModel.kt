package com.shaalevikas.app.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.app.domain.model.UserRole
import com.shaalevikas.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoleSelectionViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    fun chooseRole(role: UserRole, onComplete: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.setSelectedRole(role)
            onComplete()
        }
    }
}
