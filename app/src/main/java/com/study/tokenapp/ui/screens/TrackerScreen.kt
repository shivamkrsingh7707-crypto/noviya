package com.study.tokenapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.study.tokenapp.ui.StudyViewModel
import com.study.tokenapp.ui.theme.CyanGlow
import com.study.tokenapp.ui.theme.ElectricBlue
import com.study.tokenapp.ui.theme.IceWhite
import com.study.tokenapp.ui.theme.MidnightBg
import com.study.tokenapp.ui.theme.NavyBorder
import com.study.tokenapp.ui.theme.NavyHeroBottom
import com.study.tokenapp.ui.theme.NavyHeroTop
import com.study.tokenapp.ui.theme.NavySurface
import com.study.tokenapp.ui.theme.SlateMuted

@Composable
fun TrackerScreen(viewModel: StudyViewModel) {
    val totalTokens by viewModel.totalTokens.collectAsState()
    val trackedApps by viewModel.trackedApps.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val hasPermission by viewModel.hasUsagePermission.collectAsState()
    val todayMinutes by viewModel.todayMinutesByPackage.collectAsState()

    var showAppPicker by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MidnightBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAppPicker = true },
                containerColor = ElectricBlue,
                contentColor = IceWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Study App")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(listOf(NavyHeroTop, NavyHeroBottom))
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "STUDY TOKEN BALANCE",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanGlow,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "$totalTokens Tokens",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = IceWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "1 min study = 5 Tokens",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted
                        )
                    }
                    IconButton(onClick = { viewModel.refreshUsageAndSync() }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Sync Screen Time",
                            tint = CyanGlow
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!hasPermission) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    colors = CardDefaults.cardColors(containerColor = NavySurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Usage Access Required",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = IceWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Grant Usage Access so StudyToken can record screen time for your selected study apps.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.openUsageSettings() },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                        ) {
                            Text("Open Usage Settings", color = IceWhite)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Text(
                "Tracked Study Apps",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = IceWhite
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (trackedApps.isEmpty()) {
                Text(
                    "Tap + to add study apps (e.g., YouTube, Kindle, Khan Academy, PDF Reader).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(trackedApps, key = { it.packageName }) { app ->
                        val mins = todayMinutes[app.packageName] ?: app.lastRecordedMinutes
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, NavyBorder),
                            colors = CardDefaults.cardColors(containerColor = NavySurface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        app.appName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IceWhite,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "$mins min today • ${mins * 5} Tokens",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyanGlow
                                    )
                                }
                                IconButton(onClick = { viewModel.removeStudyApp(app) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Remove",
                                        tint = SlateMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAppPicker) {
        val trackedSet = trackedApps.map { it.packageName }.toSet()
        val filtered = installedApps.filter {
            it.packageName !in trackedSet &&
                it.appName.contains(searchQuery, ignoreCase = true)
        }
        AlertDialog(
            onDismissRequest = { showAppPicker = false },
            containerColor = NavySurface,
            title = { Text("Add Study App", color = IceWhite) },
            text = {
                Column(modifier = Modifier.height(360.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search installed apps") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn {
                        items(filtered, key = { it.packageName }) { info ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.addStudyApp(info)
                                        showAppPicker = false
                                    }
                                    .padding(vertical = 10.dp)
                            ) {
                                Text(info.appName, style = MaterialTheme.typography.bodyLarge, color = IceWhite)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppPicker = false }) {
                    Text("Close", color = CyanGlow)
                }
            }
        )
    }
}
