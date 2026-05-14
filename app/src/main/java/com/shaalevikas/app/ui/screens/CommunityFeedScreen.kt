package com.shaalevikas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shaalevikas.app.presentation.community.CommunityFeedViewModel
import com.shaalevikas.app.ui.components.FuturisticBackground
import com.shaalevikas.app.ui.components.InfoPill
import com.shaalevikas.app.ui.components.NeedCard
import com.shaalevikas.app.ui.components.SectionHeader
import com.shaalevikas.app.ui.components.TimelineItem
import com.shaalevikas.app.util.Formatters

@Composable
fun CommunityFeedScreen(
    onNeedClick: (String) -> Unit,
    viewModel: CommunityFeedViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    FuturisticBackground {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Community Feed",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp)
                )
                Text(
                    text = "Manual activity from pledges, progress notes, and local comments.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
            item {
                InfoPill(
                    text = "${state.pledges.size} pledges active",
                    icon = Icons.Rounded.Groups,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            item {
                SectionHeader(title = "Active campaigns", subtitle = "Open needs across supported schools")
            }
            items(state.needs.take(4), key = { it.id }) { need ->
                NeedCard(
                    need = need,
                    modifier = Modifier.padding(horizontal = 20.dp),
                    onClick = { onNeedClick(need.id) }
                )
            }
            item {
                SectionHeader(title = "Latest pledges", subtitle = "Commitment-based support, no payments")
            }
            items(state.pledges.take(6), key = { it.id }) { pledge ->
                TimelineItem(
                    title = pledge.supporterName,
                    body = pledge.note,
                    timestamp = pledge.timestamp,
                    meta = "${pledge.type.label} ${if (pledge.amount > 0) Formatters.compactCurrency(pledge.amount) else ""}".trim()
                )
            }
            item {
                SectionHeader(title = "Announcements", subtitle = "Progress and school updates")
            }
            items(state.updates.take(6), key = { it.id }) { update ->
                TimelineItem(
                    title = update.title,
                    body = update.description,
                    timestamp = update.timestamp,
                    meta = "${update.milestonePercent}%"
                )
            }
            item {
                SectionHeader(title = "Community comments")
            }
            items(state.comments.take(5), key = { it.id }) { comment ->
                TimelineItem(
                    title = comment.author,
                    body = comment.message,
                    timestamp = comment.timestamp,
                    meta = "Comment"
                )
            }
        }
    }
}
