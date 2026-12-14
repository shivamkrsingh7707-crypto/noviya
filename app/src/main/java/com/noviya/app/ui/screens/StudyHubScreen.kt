package com.noviya.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.noviya.app.ui.NoviyaViewModel
import com.noviya.app.ui.theme.CyanGlow
import com.noviya.app.ui.theme.ElectricBlue
import com.noviya.app.ui.theme.IceWhite
import com.noviya.app.ui.theme.MidnightBg
import com.noviya.app.ui.theme.NavyBorder
import com.noviya.app.ui.theme.NavySurface
import com.noviya.app.ui.theme.SlateMuted
import java.io.File

@Composable
fun StudyHubScreen(viewModel: NoviyaViewModel) {
    val notes by viewModel.privateNotes.collectAsState()
    val exams by viewModel.exams.collectAsState()

    var section by remember { mutableIntStateOf(0) } // 0 = Notes, 1 = Exams
    var showAddDialog by remember { mutableStateOf(false) }

    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var examSubject by remember { mutableStateOf("") }
    var examTitle by remember { mutableStateOf("") }
    var examDate by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> selectedImageUri = uri }

    Scaffold(
        containerColor = MidnightBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = ElectricBlue,
                contentColor = IceWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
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
                "Study Hub",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = IceWhite
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = section == 0,
                    onClick = { section = 0 },
                    label = { Text("Private Notes (${notes.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue,
                        selectedLabelColor = IceWhite
                    )
                )
                FilterChip(
                    selected = section == 1,
                    onClick = { section = 1 },
                    label = { Text("Exams (${exams.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue,
                        selectedLabelColor = IceWhite
                    )
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (section == 0) {
                if (notes.isEmpty()) {
                    Text(
                        "No private notes yet. Tap + to add text or photo notes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(notes, key = { it.id }) { note ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, NavyBorder),
                                colors = CardDefaults.cardColors(containerColor = NavySurface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            note.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = IceWhite
                                        )
                                        IconButton(onClick = { viewModel.deletePrivateNote(note) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SlateMuted)
                                        }
                                    }
                                    if (note.content.isNotBlank()) {
                                        Text(note.content, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                                    }
                                    note.imagePath?.let { path ->
                                        Spacer(modifier = Modifier.height(10.dp))
                                        AsyncImage(
                                            model = File(path),
                                            contentDescription = "Note Photo",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(180.dp)
                                                .clip(RoundedCornerShape(12.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (exams.isEmpty()) {
                    Text(
                        "No upcoming exams added. Tap + to track an exam.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(exams, key = { it.id }) { exam ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, NavyBorder),
                                colors = CardDefaults.cardColors(containerColor = NavySurface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(exam.title, style = MaterialTheme.typography.titleSmall, color = IceWhite)
                                        Text(
                                            "${exam.subject} • ${exam.examDateText}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CyanGlow
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteExam(exam) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SlateMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        if (section == 0) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                containerColor = NavySurface,
                title = { Text("New Private Note", color = IceWhite) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = noteTitle,
                            onValueChange = { noteTitle = it },
                            label = { Text("Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = noteContent,
                            onValueChange = { noteContent = it },
                            label = { Text("Write your note...") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { imagePicker.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, ElectricBlue)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = CyanGlow)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (selectedImageUri != null) "Photo Attached" else "Attach Photo Note", color = IceWhite)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.addPrivateNote(noteTitle, noteContent, selectedImageUri)
                        noteTitle = ""
                        noteContent = ""
                        selectedImageUri = null
                        showAddDialog = false
                    }) {
                        Text("Save", color = CyanGlow)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel", color = SlateMuted)
                    }
                }
            )
        } else {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                containerColor = NavySurface,
                title = { Text("Add Upcoming Exam", color = IceWhite) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = examSubject,
                            onValueChange = { examSubject = it },
                            label = { Text("Subject") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = examTitle,
                            onValueChange = { examTitle = it },
                            label = { Text("Exam Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = examDate,
                            onValueChange = { examDate = it },
                            label = { Text("Date (e.g., 25 Mar 2027)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.addExam(examSubject, examTitle, examDate)
                        examSubject = ""
                        examTitle = ""
                        examDate = ""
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
}
