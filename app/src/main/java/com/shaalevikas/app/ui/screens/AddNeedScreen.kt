package com.shaalevikas.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shaalevikas.app.domain.model.NeedCategory
import com.shaalevikas.app.domain.model.PriorityLevel
import com.shaalevikas.app.presentation.addneed.AddNeedViewModel
import com.shaalevikas.app.ui.components.FuturisticBackground
import com.shaalevikas.app.ui.components.ImageStage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNeedScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddNeedViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        viewModel.setBeforeImage(uri?.toString())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Need") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        FuturisticBackground(modifier = Modifier.padding(paddingValues)) {
            LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "Create a transparent infrastructure campaign",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "All entries are stored only in the current local app session.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = state.form.title,
                        onValueChange = viewModel::updateTitle,
                        label = { Text("Need title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = state.form.description,
                        onValueChange = viewModel::updateDescription,
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MenuButton(
                            label = state.form.category.label,
                            modifier = Modifier.weight(1f),
                            items = NeedCategory.entries.map { it.label },
                            onSelect = { label ->
                                viewModel.selectCategory(NeedCategory.entries.first { it.label == label })
                            }
                        )
                        MenuButton(
                            label = state.form.priority.label,
                            modifier = Modifier.weight(1f),
                            items = PriorityLevel.entries.map { it.label },
                            onSelect = { label ->
                                viewModel.selectPriority(PriorityLevel.entries.first { it.label == label })
                            }
                        )
                    }
                }
                item {
                    MenuButton(
                        label = state.schools.firstOrNull { it.id == state.form.selectedSchoolId }?.name ?: "Choose school",
                        items = state.schools.map { it.name },
                        onSelect = { name ->
                            state.schools.firstOrNull { it.name == name }?.let { viewModel.selectSchool(it.id) }
                        }
                    )
                }
                item {
                    OutlinedTextField(
                        value = state.form.estimatedCost,
                        onValueChange = viewModel::updateEstimatedCost,
                        label = { Text("Estimated cost") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    ImageStage(image = state.form.beforeImage, label = "Before photo")
                }
                item {
                    OutlinedButton(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null)
                        Text("Choose before photo", modifier = Modifier.padding(start = 8.dp))
                    }
                }
                item {
                    state.form.error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Button(
                        onClick = { viewModel.save(onSaved) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !state.form.saving
                    ) {
                        Text(if (state.form.saving) "Saving..." else "Publish need")
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuButton(
    label: String,
    items: List<String>,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(label, modifier = Modifier.weight(1f), maxLines = 1)
            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
