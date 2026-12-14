package com.study.tokenapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.study.tokenapp.data.local.ChapterStatus
import com.study.tokenapp.ui.StudyViewModel
import com.study.tokenapp.ui.theme.CyanGlow
import com.study.tokenapp.ui.theme.ElectricBlue
import com.study.tokenapp.ui.theme.IceWhite
import com.study.tokenapp.ui.theme.MidnightBg
import com.study.tokenapp.ui.theme.NavyBorder
import com.study.tokenapp.ui.theme.NavyElevated
import com.study.tokenapp.ui.theme.NavySurface
import com.study.tokenapp.ui.theme.SlateMuted

@Composable
fun SyllabusScreen(viewModel: StudyViewModel) {
    val chapters by viewModel.syllabusChapters.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var subjectInput by remember { mutableStateOf("") }
    var chapterInput by remember { mutableStateOf("") }

    val completedCount = chapters.count { it.status == ChapterStatus.COMPLETED }
    val progress = if (chapters.isEmpty()) 0f else completedCount.toFloat() / chapters.size

    Scaffold(
        containerColor = MidnightBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = ElectricBlue,
                contentColor = IceWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Chapter")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                "Syllabus Tracker",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = IceWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "$completedCount of ${chapters.size} chapters completed",
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CyanGlow,
                trackColor = NavyElevated
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (chapters.isEmpty()) {
                Text(
                    "Tap + to add your subjects and chapters. Tap any chapter to cycle Not Started → In Progress → Completed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(chapters, key = { it.id }) { chapter ->
                        val statusIcon = when (chapter.status) {
                            ChapterStatus.NOT_STARTED -> Icons.Default.RadioButtonUnchecked
                            ChapterStatus.IN_PROGRESS -> Icons.Default.Schedule
                            ChapterStatus.COMPLETED -> Icons.Default.CheckCircle
                        }
                        val statusLabel = when (chapter.status) {
                            ChapterStatus.NOT_STARTED -> "Not Started"
                            ChapterStatus.IN_PROGRESS -> "In Progress"
                            ChapterStatus.COMPLETED -> "Completed"
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.cycleChapterStatus(chapter) },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, NavyBorder),
                            colors = CardDefaults.cardColors(containerColor = NavySurface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = statusIcon,
                                        contentDescription = statusLabel,
                                        tint = if (chapter.status == ChapterStatus.COMPLETED) CyanGlow else ElectricBlue
                                    )
                                    Column {
                                        Text(
                                            chapter.chapterTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = IceWhite
                                        )
                                        Text(
                                            "${chapter.subject} • $statusLabel",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateMuted
                                        )
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteChapter(chapter) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete Chapter",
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

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = NavySurface,
            title = { Text("Add Syllabus Chapter", color = IceWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subjectInput,
                        onValueChange = { subjectInput = it },
                        label = { Text("Subject (e.g., Physics)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = chapterInput,
                        onValueChange = { chapterInput = it },
                        label = { Text("Chapter Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addChapter(subjectInput, chapterInput)
                    subjectInput = ""
                    chapterInput = ""
                    showAddDialog = false
                }) {
                    Text("Add", color = CyanGlow)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = SlateMuted)
                }
            }
        )
    }
}
