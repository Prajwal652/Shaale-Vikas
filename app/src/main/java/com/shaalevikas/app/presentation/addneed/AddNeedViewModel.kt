package com.shaalevikas.app.presentation.addneed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.app.domain.model.AppSettings
import com.shaalevikas.app.domain.model.NeedCategory
import com.shaalevikas.app.domain.model.PriorityLevel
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

data class AddNeedFormState(
    val title: String = "",
    val description: String = "",
    val estimatedCost: String = "",
    val category: NeedCategory = NeedCategory.CLASSROOM_REPAIR,
    val priority: PriorityLevel = PriorityLevel.HIGH,
    val selectedSchoolId: String = "school_hulikere",
    val beforeImage: String? = null,
    val saving: Boolean = false,
    val error: String? = null
)

data class AddNeedUiState(
    val settings: AppSettings = AppSettings(),
    val schools: List<School> = emptyList(),
    val form: AddNeedFormState = AddNeedFormState()
)

@HiltViewModel
class AddNeedViewModel @Inject constructor(
    private val communityRepository: CommunityRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {
    private val form = MutableStateFlow(AddNeedFormState())

    val uiState: StateFlow<AddNeedUiState> = combine(
        settingsRepository.settings,
        communityRepository.schools,
        form
    ) { settings, schools, formState ->
        AddNeedUiState(
            settings = settings,
            schools = schools,
            form = formState.copy(selectedSchoolId = formState.selectedSchoolId.ifBlank { settings.selectedSchoolId })
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AddNeedUiState()
    )

    fun updateTitle(value: String) = form.update { it.copy(title = value, error = null) }

    fun updateDescription(value: String) = form.update { it.copy(description = value, error = null) }

    fun updateEstimatedCost(value: String) = form.update { it.copy(estimatedCost = value.filter { char -> char.isDigit() }, error = null) }

    fun selectCategory(value: NeedCategory) = form.update { it.copy(category = value) }

    fun selectPriority(value: PriorityLevel) = form.update { it.copy(priority = value) }

    fun selectSchool(schoolId: String) = form.update { it.copy(selectedSchoolId = schoolId) }

    fun setBeforeImage(uri: String?) = form.update { it.copy(beforeImage = uri) }

    fun save(onSaved: () -> Unit) {
        viewModelScope.launch {
            val current = uiState.value.form
            val amount = current.estimatedCost.toLongOrNull() ?: 0L
            if (current.title.isBlank() || current.description.isBlank() || amount <= 0L) {
                form.update { it.copy(error = "Add a title, description, and valid estimated cost.") }
                return@launch
            }
            form.update { it.copy(saving = true) }
            communityRepository.addNeed(
                title = current.title,
                description = current.description,
                category = current.category,
                estimatedCost = amount,
                priority = current.priority,
                beforeImage = current.beforeImage,
                schoolId = current.selectedSchoolId
            )
            form.update { AddNeedFormState() }
            onSaved()
        }
    }
}
