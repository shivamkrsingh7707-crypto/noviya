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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.LaunchedEffect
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
import com.noviya.app.ui.components.LiquidGlassCard
import com.noviya.app.ui.theme.IceWhite
import com.noviya.app.ui.theme.LocalNoviyaTheme
import com.noviya.app.ui.theme.MidnightBg
import com.noviya.app.ui.theme.NavyBorder
import com.noviya.app.ui.theme.NavySurface
import com.noviya.app.ui.theme.SlateMuted
import kotlinx.coroutines.delay

@Composable
fun FocusScreen(viewModel: NoviyaViewModel) {
    val theme = LocalNoviyaTheme.current
    val totalTokens by viewModel.totalTokens.collectAsState()
    val trackedApps by viewModel.trackedApps.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val hasPermission by viewModel.hasUsagePermission.collectAsState()
    val todaySeconds by viewModel.todaySecondsByPackage.collectAsState()

    val selectedMinutes by viewModel.selectedDurationMinutes.collectAsState()
    val remainingSeconds by viewModel.remainingSeconds.collectAsState()
    val isRunning by viewModel.isTimerRunning.collectAsState()
    val focusSubject by viewModel.focusSubject.collectAsState()

    var showAppPicker by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            viewModel.refreshUsageAndSync()
            delay(15_000L)
        }
    }

    val minsLeft = remainingSeconds / 60
    val secsLeft = remainingSeconds % 60
    val timerFormatted = "%02d:%02d".format(minsLeft, secsLeft)

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAppPicker = true },
                containerColor = theme.primary,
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
                        .background(Brush.linearGradient(listOf(theme.heroTop, theme.heroBottom)))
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
                                color = theme.glow,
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
                            Icon(Icons.Default.Refresh, contentDescription = "Sync Screen Time", tint = theme.glow)
                        }
                    }
                }
            }

            item {
                val totalSecs = (selectedMinutes * 60L).coerceAtLeast(1L)
                val progressFraction = remainingSeconds.toFloat() / totalSecs.toFloat()
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp, highlightBorder = true, elevation = 16.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Focus Timer • $focusSubject", style = MaterialTheme.typography.titleSmall, color = theme.glow)
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 4.dp)) {
                            androidx.compose.foundation.Canvas(modifier = Modifier.height(156.dp).fillMaxWidth(0.55f)) {
                                val diameter = minOf(size.width, size.height)
                                val stroke = 10.dp.toPx()
                                val topLeft = androidx.compose.ui.geometry.Offset((size.width - diameter) / 2f + stroke / 2f, (size.height - diameter) / 2f + stroke / 2f)
                                val arcSize = androidx.compose.ui.geometry.Size(diameter - stroke, diameter - stroke)
                                drawArc(
                                    color = theme.primary.copy(alpha = 0.22f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(theme.primary, theme.glow, theme.primary)),
                                    startAngle = -90f,
                                    sweepAngle = 360f * progressFraction,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                )
                            }
                            Text(timerFormatted, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = IceWhite)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 25, 50).forEach { preset ->
                                FilterChip(
                                    selected = selectedMinutes == preset,
                                    onClick = { viewModel.setFocusPreset(preset) },
                                    label = { Text("${preset}m") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = theme.primary,
                                        selectedLabelColor = IceWhite
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { viewModel.toggleTimer() },
                                colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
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
                                Icon(Icons.Default.RestartAlt, contentDescription = null, tint = theme.glow)
                                Text(" Reset", color = IceWhite)
                            }
                        }
                    }
                }
            }

            if (!hasPermission) {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Usage Access Required", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = IceWhite)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Enable Usage Access so Noviya can count real-time screen time from your added study apps.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.openUsageSettings() },
                                colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                            ) {
                                Text("Open Usage Settings", color = IceWhite)
                            }
                        }
                    }
                }
            }

            item {
                Text("Tracked Study Apps", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = IceWhite)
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
                    val secs = todaySeconds[app.packageName] ?: app.lastRecordedSeconds
                    val mins = secs / 60L
                    val remSecs = secs % 60L
                    val earnedTokens = app.totalEarnedSeconds / 12L
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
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
                                    "${mins}m ${remSecs}s today • +$earnedTokens Tokens earned",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = theme.glow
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
            it.packageName !in trackedSet && it.appName.contains(searchQuery, ignoreCase = true)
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
                    Text("Close", color = theme.glow)
                }
            }
        )
    }
}
