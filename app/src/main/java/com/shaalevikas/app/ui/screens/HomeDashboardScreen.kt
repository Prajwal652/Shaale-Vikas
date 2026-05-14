package com.shaalevikas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shaalevikas.app.domain.model.UserRole
import com.shaalevikas.app.presentation.home.HomeViewModel
import com.shaalevikas.app.ui.components.FuturisticBackground
import com.shaalevikas.app.ui.components.ImageStage
import com.shaalevikas.app.ui.components.NeedCard
import com.shaalevikas.app.ui.components.SectionHeader
import com.shaalevikas.app.ui.components.StatCard
import com.shaalevikas.app.ui.components.TimelineItem
import com.shaalevikas.app.util.Formatters

@Composable
fun HomeDashboardScreen(
    onNeedClick: (String) -> Unit,
    onAddNeed: () -> Unit,
    onInsights: () -> Unit,
    onProgress: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    FuturisticBackground {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HomeHero(
                    title = state.selectedSchool?.name ?: "Shaale-Vikas",
                    subtitle = state.selectedSchool?.story ?: "Community-powered school infrastructure support.",
                    location = state.selectedSchool?.location ?: "Manual dashboard",
                    onInsights = onInsights,
                    onProgress = onProgress
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = "Collected",
                        value = Formatters.compactCurrency(state.stats.totalCollected),
                        icon = Icons.Rounded.TrendingUp,
                        modifier = Modifier.weight(1f),
                        accent = MaterialTheme.colorScheme.primary
                    )
                    StatCard(
                        label = "Active needs",
                        value = state.stats.activeNeeds.toString(),
                        icon = Icons.Rounded.Build,
                        modifier = Modifier.weight(1f),
                        accent = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = "Pledges",
                        value = state.stats.pledgeCount.toString(),
                        icon = Icons.Rounded.Group,
                        modifier = Modifier.weight(1f),
                        accent = MaterialTheme.colorScheme.tertiary
                    )
                    StatCard(
                        label = "Students",
                        value = state.stats.studentsImpacted.toString(),
                        icon = Icons.Rounded.School,
                        modifier = Modifier.weight(1f),
                        accent = MaterialTheme.colorScheme.primary
                    )
                }
            }
            item {
                if (state.settings.selectedRole == UserRole.HEADMASTER) {
                    Button(
                        onClick = onAddNeed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Add infrastructure need", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
            item {
                SectionHeader(
                    title = "Featured urgent needs",
                    subtitle = "High-priority campaigns that need community action"
                )
            }
            items(state.urgentNeeds, key = { it.id }) { need ->
                NeedCard(
                    need = need,
                    modifier = Modifier.padding(horizontal = 20.dp),
                    onClick = { onNeedClick(need.id) }
                )
            }
            item {
                SectionHeader(
                    title = "Before / After highlights",
                    subtitle = "Visible progress builds confidence"
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.highlights, key = { it.id }) { need ->
                        HighlightCard(needTitle = need.title, progress = need.progressPercent)
                    }
                }
            }
            item {
                SectionHeader(
                    title = "Recent community updates",
                    subtitle = "Manual activity feed from school progress"
                )
            }
            items(state.updates, key = { it.id }) { update ->
                TimelineItem(
                    title = update.title,
                    body = update.description,
                    timestamp = update.timestamp,
                    meta = "${update.milestonePercent}% milestone"
                )
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun HomeHero(
    title: String,
    subtitle: String,
    location: String,
    onInsights: () -> Unit,
    onProgress: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 6.dp,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.10f),
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.10f)
                        )
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Shaale-Vikas",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = location,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onProgress, shape = RoundedCornerShape(8.dp)) {
                    Icon(Icons.Rounded.Timeline, contentDescription = null)
                    Text("Updates", modifier = Modifier.padding(start = 8.dp))
                }
                OutlinedButton(onClick = onInsights, shape = RoundedCornerShape(8.dp)) {
                    Icon(Icons.Rounded.Insights, contentDescription = null)
                    Text("Guide", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun HighlightCard(needTitle: String, progress: Int) {
    ElevatedCard(
        modifier = Modifier.width(280.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            ImageStage(image = null, label = "$progress% ready", modifier = Modifier.fillMaxWidth())
            Text(
                text = needTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
