package com.shaalevikas.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shaalevikas.app.domain.model.NeedStatus
import com.shaalevikas.app.domain.model.SchoolNeed
import com.shaalevikas.app.domain.model.UserRole
import com.shaalevikas.app.presentation.progress.ProgressTrackingViewModel
import com.shaalevikas.app.ui.components.FuturisticBackground
import com.shaalevikas.app.ui.components.InfoPill
import com.shaalevikas.app.ui.components.SectionHeader
import com.shaalevikas.app.ui.components.TimelineItem
import com.shaalevikas.app.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressTrackingScreen(
    onBack: (() -> Unit)?,
    onNeedClick: (String) -> Unit,
    viewModel: ProgressTrackingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedNeed by remember { mutableStateOf<SchoolNeed?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Progress Tracking") },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        FuturisticBackground(modifier = Modifier.padding(paddingValues)) {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeader(
                        title = "Campaign progress",
                        subtitle = "Update collected support and completion status manually"
                    )
                }
                items(state.needs, key = { it.id }) { need ->
                    ProgressNeedCard(
                        need = need,
                        canUpdate = state.settings.selectedRole == UserRole.HEADMASTER,
                        onClick = { onNeedClick(need.id) },
                        onUpdate = { selectedNeed = need }
                    )
                }
                item {
                    SectionHeader(
                        title = "Latest milestones",
                        subtitle = "Local timeline for school infrastructure progress"
                    )
                }
                items(state.updates, key = { it.id }) { update ->
                    TimelineItem(
                        title = update.title,
                        body = update.description,
                        timestamp = update.timestamp,
                        meta = "${update.milestonePercent}%"
                    )
                }
            }
        }
    }

    selectedNeed?.let { need ->
        UpdateProgressDialog(
            need = need,
            onDismiss = { selectedNeed = null },
            onSave = { amount, status, afterImage ->
                viewModel.updateProgress(need.id, amount, status, afterImage)
                selectedNeed = null
            }
        )
    }
}

@Composable
private fun ProgressNeedCard(
    need: SchoolNeed,
    canUpdate: Boolean,
    onClick: () -> Unit,
    onUpdate: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 3.dp,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = need.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = need.category.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                InfoPill(text = need.status.label)
            }
            LinearProgressIndicator(
                progress = need.progress,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${Formatters.currency(need.collectedAmount)} / ${Formatters.currency(need.estimatedCost)}",
                    style = MaterialTheme.typography.labelLarge
                )
                if (canUpdate) {
                    OutlinedButton(onClick = onUpdate, shape = RoundedCornerShape(8.dp)) {
                        Icon(Icons.Rounded.Done, contentDescription = null)
                        Text("Update", modifier = Modifier.padding(start = 6.dp))
                    }
                } else {
                    InfoPill(text = "${need.progressPercent}%")
                }
            }
        }
    }
}

@Composable
private fun UpdateProgressDialog(
    need: SchoolNeed,
    onDismiss: () -> Unit,
    onSave: (Long, NeedStatus, String?) -> Unit
) {
    var amount by remember { mutableStateOf(need.collectedAmount.toString()) }
    var status by remember { mutableStateOf(need.status) }
    var expanded by remember { mutableStateOf(false) }
    var afterImage by remember { mutableStateOf<String?>(need.afterImage) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        afterImage = uri?.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update progress") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(need.title, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { char -> char.isDigit() } },
                    label = { Text("Collected amount") },
                    singleLine = true
                )
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(status.label, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    NeedStatus.entries.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item.label) },
                            onClick = {
                                status = item
                                expanded = false
                            }
                        )
                    }
                }
                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (afterImage == null) "Choose after photo" else "After photo selected")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(amount.toLongOrNull() ?: need.collectedAmount, status, afterImage) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
