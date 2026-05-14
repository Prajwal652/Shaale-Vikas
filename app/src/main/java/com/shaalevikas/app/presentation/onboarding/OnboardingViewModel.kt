package com.shaalevikas.app.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.app.domain.model.AppSettings
import com.shaalevikas.app.domain.model.School
import com.shaalevikas.app.domain.repository.CommunityRepository
import com.shaalevikas.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingFormState(
    val name: String = "",
    val phone: String = "",
    val village: String = "",
    val selectedSchoolId: String = "school_hulikere",
    val saving: Boolean = false
)

data class OnboardingUiState(
    val settings: AppSettings = AppSettings(),
    val schools: List<School> = emptyList(),
    val form: OnboardingFormState = OnboardingFormState()
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val communityRepository: CommunityRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val form = MutableStateFlow(OnboardingFormState())

    val uiState: StateFlow<OnboardingUiState> = combine(
        settingsRepository.settings,
        communityRepository.schools,
        form
    ) { settings, schools, formState ->
        OnboardingUiState(
            settings = settings,
            schools = schools,
            form = formState.copy(selectedSchoolId = formState.selectedSchoolId.ifBlank { settings.selectedSchoolId })
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OnboardingUiState()
    )

    fun updateName(value: String) = form.update { it.copy(name = value) }

    fun updatePhone(value: String) = form.update { it.copy(phone = value) }

    fun updateVillage(value: String) = form.update { it.copy(village = value) }

    fun selectSchool(schoolId: String) = form.update { it.copy(selectedSchoolId = schoolId) }

    fun complete(onComplete: () -> Unit) {
        viewModelScope.launch {
            val current = uiState.value
            form.update { it.copy(saving = true) }
            communityRepository.updateProfile(
                name = current.form.name,
                phone = current.form.phone,
                village = current.form.village,
                role = current.settings.selectedRole,
                schoolId = current.form.selectedSchoolId
            )
            settingsRepository.setSelectedSchool(current.form.selectedSchoolId)
            settingsRepository.setOnboardingComplete(true)
            form.update { it.copy(saving = false) }
            onComplete()
        }
    }
}
