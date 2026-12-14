package com.study.tokenapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.study.tokenapp.ui.StudyViewModel
import com.study.tokenapp.ui.theme.CyanGlow
import com.study.tokenapp.ui.theme.ElectricBlue
import com.study.tokenapp.ui.theme.IceWhite
import com.study.tokenapp.ui.theme.NavyBorder
import com.study.tokenapp.ui.theme.NavyElevated
import com.study.tokenapp.ui.theme.NavySurface
import com.study.tokenapp.ui.theme.SlateMuted

@Composable
fun LeaderboardScreen(viewModel: StudyViewModel) {
    val entries by viewModel.top20Leaderboard.collectAsState()
    val displayName by viewModel.displayName.collectAsState()

    var showNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(displayName) { mutableStateOf(displayName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Top 20 Leaderboard",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite
                )
                Text(
                    if (viewModel.isFirebaseConnected) "Live real-time rankings"
                    else "Offline preview (add google-services.json for live sync)",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
            }
            IconButton(onClick = { showNameDialog = true }) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Display Name", tint = CyanGlow)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(entries, key = { index, item -> "${index}_${item.uid}" }) { index, entry ->
                val rank = index + 1
                val isTopThree = rank <= 3
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isTopThree) ElectricBlue else NavyBorder),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isTopThree) NavyElevated else NavySurface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "#$rank",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isTopThree) CyanGlow else ElectricBlue
                            )
                            Text(
                                entry.displayName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = IceWhite
                            )
                        }
                        Text(
                            "${entry.tokens} Tokens",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = CyanGlow
                        )
                    }
                }
            }
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = NavySurface,
            title = { Text("Your Leaderboard Name", color = IceWhite) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("Display Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateDisplayName(draftName)
                    showNameDialog = false
                }) {
                    Text("Save", color = CyanGlow)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Cancel", color = SlateMuted)
                }
            }
        )
    }
}
