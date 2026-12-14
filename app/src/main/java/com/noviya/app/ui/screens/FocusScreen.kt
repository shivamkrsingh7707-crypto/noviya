package com.noviya.app.ui.screens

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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.sp
import com.noviya.app.ui.NoviyaViewModel
import com.noviya.app.ui.theme.CyanGlow
import com.noviya.app.ui.theme.ElectricBlue
import com.noviya.app.ui.theme.IceWhite
import com.noviya.app.ui.theme.MidnightBg
import com.noviya.app.ui.theme.NavyBorder
import com.noviya.app.ui.theme.NavyElevated
import com.noviya.app.ui.theme.NavyHeroBottom
import com.noviya.app.ui.theme.NavyHeroTop
import com.noviya.app.ui.theme.NavySurface
import com.noviya.app.ui.theme.SlateMuted

@Composable
fun FocusScreen(viewModel: NoviyaViewModel) {
    val totalTokens by viewModel.totalTokens.collectAsState()
    val trackedApps by viewModel.trackedApps.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val hasPermission by viewModel.hasUsagePermission.collectAsState()
    val todayMinutes by viewModel.todayMinutesByPackage.collectAsState()

    val selectedMinutes by viewModel.selectedDurationMinutes.collectAsState()
    val remainingSeconds by viewModel.remainingSeconds.collectAsState()
    val isRunning by viewModel.isTimerRunning.collectAsState()
    val focusSubject by viewModel.focusSubject.collectAsState()

    var showAppPicker by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val minsLeft = remainingSeconds / 60
    val secsLeft = remainingSeconds % 60
    val timerFormatted = "%02d:%02d".format(minsLeft, secsLeft)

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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(NavyHeroTop, NavyHeroBottom)))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "NOVIYA TOKEN BALANCE",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanGlow,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "$totalTokens Tokens",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = IceWhite
                            )
                            Text(
                                "1 min focus or study app = 5 Tokens",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted
                            )
                        }
                        IconButton(onClick = { viewModel.refreshUsageAndSync() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Sync Screen Time", tint = CyanGlow)
                        }
                    }
                }
            }

            // FocusX Pomodoro Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    colors = CardDefaults.cardColors(containerColor = NavySurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Focus Timer • $focusSubject",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyanGlow
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            timerFormatted,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold,
                            color = IceWhite
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 25, 50).forEach { preset ->
                                FilterChip(
                                    selected = selectedMinutes == preset,
                                    onClick = { viewModel.setFocusPreset(preset) },
                                    label = { Text("${preset}m") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricBlue,
                                        selectedLabelColor = IceWhite
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { viewModel.toggleTimer() },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                            ) {
                                Icon(
                                    if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = IceWhite
                                )
                                Text(if (isRunning) " Pause" else " Start Focus", color = IceWhite)
                            }
                            OutlinedButton(
                                onClick = { viewModel.resetTimer() },
                                border = BorderStroke(1.dp, NavyBorder)
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, tint = CyanGlow)
                                Text(" Reset", color = IceWhite)
                            }
                        }
                    }
                }
            }

            if (!hasPermission) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, NavyBorder),
                        colors = CardDefaults.cardColors(containerColor = NavyElevated)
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
                                "Enable Usage Access to earn 5 Tokens/min automatically from your added study apps.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.openUsageSettings() },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                            ) {
                                Text("Open Usage Settings", color = IceWhite)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Tracked Study Apps",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = IceWhite
                )
            }

            if (trackedApps.isEmpty()) {
                item {
                    Text(
                        "Tap + to add study apps (YouTube, Kindle, Khan Academy, PDF Reader, etc.).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted
                    )
                }
            } else {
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
                                Text(app.appName, style = MaterialTheme.typography.titleSmall, color = IceWhite)
                                Text(
                                    "$mins min today • ${mins * 5} Tokens",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyanGlow
                                )
                            }
                            IconButton(onClick = { viewModel.removeStudyApp(app) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = SlateMuted)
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
