package com.shaalevikas.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolunteerActivism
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shaalevikas.app.domain.model.PledgeType
import com.shaalevikas.app.domain.model.UserRole
import com.shaalevikas.app.presentation.need.NeedDetailsViewModel
import com.shaalevikas.app.ui.components.EmptyState
import com.shaalevikas.app.ui.components.FuturisticBackground
import com.shaalevikas.app.ui.components.ImageStage
import com.shaalevikas.app.ui.components.InfoPill
import com.shaalevikas.app.ui.components.SectionHeader
import com.shaalevikas.app.ui.components.TimelineItem
import com.shaalevikas.app.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeedDetailsScreen(
    onBack: () -> Unit,
    onViewUpdates: () -> Unit,
    viewModel: NeedDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pledgeDialog by remember { mutableStateOf(false) }
    var comment by remember { mutableStateOf("") }
    val context = LocalContext.current
    val need = state.need

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Need Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (need != null && state.settings.selectedRole == UserRole.HEADMASTER) {
                        IconButton(
                            onClick = { viewModel.deleteNeed(onBack) }
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete need")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        FuturisticBackground(modifier = Modifier.padding(paddingValues)) {
            if (need == null && state.missing) {
                EmptyState(
                    title = "Need not found",
                    body = "This local campaign is no longer available."
                )
            } else if (need != null) {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(modifier = Modifier.padding(20.dp)) {
                            InfoPill(text = need.priority.label)
                            Text(
                                text = need.title,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                            Text(
                                text = state.school?.name.orEmpty(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Text(
                                text = need.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                    item {
                        ImageStage(
                            image = need.beforeImage,
                            label = "Before photo",
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                    item {
                        ImageStage(
                            image = need.afterImage,
                            label = "After photo",
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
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
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${need.progressPercent}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                LinearProgressIndicator(
                                    progress = need.progress,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(9.dp)
                                )
                                Text(
                                    text = "${Formatters.currency(need.collectedAmount)} collected of ${Formatters.currency(need.estimatedCost)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { pledgeDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null)
                                Text("Pledge Support", modifier = Modifier.padding(start = 8.dp))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val shareText = "${need.title}\n${need.description}\nProgress: ${need.progressPercent}%"
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share campaign"))
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null)
                                    Text("Share", modifier = Modifier.padding(start = 8.dp))
                                }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.pledge(PledgeType.VOLUNTEER, 0L, "Volunteer support pledged.")
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Rounded.VolunteerActivism, contentDescription = null)
                                    Text("Volunteer", modifier = Modifier.padding(start = 8.dp))
                                }
                            }
                            OutlinedButton(
                                onClick = onViewUpdates,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("View Updates")
                            }
                        }
                    }
                    item {
                        SectionHeader(
                            title = "Community pledges",
                            subtitle = "${state.pledges.size} commitments recorded locally"
                        )
                    }
                    items(state.pledges, key = { it.id }) { pledge ->
                        TimelineItem(
                            title = pledge.supporterName,
                            body = pledge.note,
                            timestamp = pledge.timestamp,
                            meta = "${pledge.type.label} ${if (pledge.amount > 0) Formatters.compactCurrency(pledge.amount) else ""}".trim()
                        )
                    }
                    item {
                        SectionHeader(title = "Timeline updates")
                    }
                    items(state.updates, key = { it.id }) { update ->
                        TimelineItem(
                            title = update.title,
                            body = update.description,
                            timestamp = update.timestamp,
                            meta = "${update.milestonePercent}%"
                        )
                    }
                    item {
                        SectionHeader(title = "Comments")
                    }
                    item {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = comment,
                                onValueChange = { comment = it },
                                modifier = Modifier.weight(1f),
                                label = { Text("Add comment") },
                                minLines = 1
                            )
                            IconButton(
                                onClick = {
                                    viewModel.addComment(comment)
                                    comment = ""
                                }
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = "Send comment")
                            }
                        }
                    }
                    items(state.comments, key = { it.id }) { item ->
                        TimelineItem(
                            title = item.author,
                            body = item.message,
                            timestamp = item.timestamp
                        )
                    }
                }
            }
        }
    }

    if (pledgeDialog && need != null) {
        PledgeDialog(
            onDismiss = { pledgeDialog = false },
            onPledge = { type, amount, note ->
                viewModel.pledge(type, amount, note)
                pledgeDialog = false
            }
        )
    }
}

@Composable
private fun PledgeDialog(
    onDismiss: () -> Unit,
    onPledge: (PledgeType, Long, String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var type by remember { mutableStateOf(PledgeType.FUNDS) }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pledge support") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(type.label, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    PledgeType.entries.forEach { pledgeType ->
                        DropdownMenuItem(
                            text = { Text(pledgeType.label) },
                            onClick = {
                                type = pledgeType
                                expanded = false
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { char -> char.isDigit() } },
                    label = { Text("Symbolic amount") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Commitment note") },
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onPledge(type, amount.toLongOrNull() ?: 0L, note) }) {
                Text("Save pledge")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
