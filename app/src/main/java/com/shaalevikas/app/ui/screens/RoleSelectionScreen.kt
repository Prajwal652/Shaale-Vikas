package com.shaalevikas.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.shaalevikas.app.domain.model.UserRole
import com.shaalevikas.app.presentation.onboarding.RoleSelectionViewModel
import com.shaalevikas.app.ui.components.FuturisticBackground
import com.shaalevikas.app.ui.components.InfoPill

@Composable
fun RoleSelectionScreen(
    onContinue: () -> Unit,
    viewModel: RoleSelectionViewModel = hiltViewModel()
) {
    var selectedRole by remember { mutableStateOf(UserRole.SUPPORTER) }

    FuturisticBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.Center
        ) {
            InfoPill(text = "Manual setup")
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Choose how you will use Shaale-Vikas",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "No sign-in is required. Your role only shapes the local app experience.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(28.dp))
            RoleCard(
                role = UserRole.HEADMASTER,
                icon = Icons.Rounded.ManageAccounts,
                selected = selectedRole == UserRole.HEADMASTER,
                onClick = { selectedRole = UserRole.HEADMASTER }
            )
            Spacer(modifier = Modifier.height(12.dp))
            RoleCard(
                role = UserRole.SUPPORTER,
                icon = Icons.Rounded.Groups,
                selected = selectedRole == UserRole.SUPPORTER,
                onClick = { selectedRole = UserRole.SUPPORTER }
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = { viewModel.chooseRole(selectedRole, onContinue) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Continue")
            }
        }
    }
}

@Composable
private fun RoleCard(
    role: UserRole,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val cardModifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)

    if (selected) {
        ElevatedCard(
            modifier = cardModifier,
            shape = RoundedCornerShape(8.dp)
        ) {
            RoleContent(role, icon)
        }
    } else {
        OutlinedCard(
            modifier = cardModifier,
            shape = RoundedCornerShape(8.dp)
        ) {
            RoleContent(role, icon)
        }
    }
}

@Composable
private fun RoleContent(role: UserRole, icon: ImageVector) {
    Row(
        modifier = Modifier.padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = role.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = role.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
