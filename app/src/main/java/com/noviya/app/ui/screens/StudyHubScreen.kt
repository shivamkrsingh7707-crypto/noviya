package com.noviya.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.noviya.app.data.local.NoteFolderEntity
import com.noviya.app.ui.NoviyaViewModel
import com.noviya.app.ui.components.LiquidGlassCard
import com.noviya.app.ui.theme.IceWhite
import com.noviya.app.ui.theme.LocalNoviyaTheme
import com.noviya.app.ui.theme.MidnightBg
import com.noviya.app.ui.theme.NavySurface
import com.noviya.app.ui.theme.SlateMuted
import java.io.File

@Composable
fun StudyHubScreen(viewModel: NoviyaViewModel) {
    val theme = LocalNoviyaTheme.current
    val folders by viewModel.noteFolders.collectAsState()
    val notes by viewModel.privateNotes.collectAsState()
    val exams by viewModel.exams.collectAsState()

    var section by remember { mutableIntStateOf(0) } // 0 = Notes Folders, 1 = Exams
    var activeFolder by remember { mutableStateOf<NoteFolderEntity?>(null) }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showSketchDialog by remember { mutableStateOf(false) }
    var showMindmapDialog by remember { mutableStateOf(false) }
    var showAddExamDialog by remember { mutableStateOf(false) }
    var fullscreenPhotoPath by remember { mutableStateOf<String?>(null) }

    var folderNameInput by remember { mutableStateOf("") }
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
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (section == 0) {
                        if (activeFolder == null) showCreateFolderDialog = true
                        else showAddNoteDialog = true
                    } else {
                        showAddExamDialog = true
                    }
                },
                containerColor = theme.primary,
                contentColor = IceWhite
            ) {
                Icon(
                    if (section == 0 && activeFolder == null) Icons.Default.CreateNewFolder else Icons.Default.Add,
                    contentDescription = "Add"
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Study Hub", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = IceWhite)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = section == 0,
                    onClick = { section = 0 },
                    label = { Text("Notes (${notes.size})") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = theme.primary, selectedLabelColor = IceWhite)
                )
                FilterChip(
                    selected = section == 1,
                    onClick = { section = 1 },
                    label = { Text("Exams (${exams.size})") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = theme.primary, selectedLabelColor = IceWhite)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (section == 0) {
                if (activeFolder == null) {
                    if (folders.isEmpty()) {
                        Text(
                            "Tap + to create a Subject Folder (e.g., Physics, Biology) and organize your notes, exact photos, sketches, and mindmaps inside.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(folders, key = { it.id }) { folder ->
                                val count = notes.count { it.folderId == folder.id }
                                LiquidGlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { activeFolder = folder }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Icon(Icons.Default.Folder, contentDescription = null, tint = theme.glow)
                                            Column {
                                                Text(folder.subjectName, style = MaterialTheme.typography.titleMedium, color = IceWhite, fontWeight = FontWeight.SemiBold)
                                                Text("$count notes", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                                            }
                                        }
                                        IconButton(onClick = { viewModel.deleteNoteFolder(folder) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Folder", tint = SlateMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val folder = activeFolder!!
                    val folderNotes = notes.filter { it.folderId == folder.id }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { activeFolder = null }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = theme.glow)
                            }
                            Text(folder.subjectName, style = MaterialTheme.typography.titleLarge, color = IceWhite, fontWeight = FontWeight.Bold)
                        }
                        Row {
                            IconButton(onClick = { showSketchDialog = true }) {
                                Icon(Icons.Default.Brush, contentDescription = "Pencil Sketch", tint = theme.glow)
                            }
                            IconButton(onClick = { showMindmapDialog = true }) {
                                Icon(Icons.Default.AccountTree, contentDescription = "Mindmap", tint = theme.glow)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    if (folderNotes.isEmpty()) {
                        Text(
                            "Empty folder. Tap + for text/photo note, brush icon for pencil sketch, or tree icon for mindmap.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(folderNotes, key = { it.id }) { note ->
                                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = IceWhite)
                                            IconButton(onClick = { viewModel.deletePrivateNote(note) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SlateMuted)
                                            }
                                        }
                                        if (note.content.isNotBlank()) {
                                            Text(note.content, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                                        }
                                        if (note.isMindmap) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            val parsed = remember(note.mindmapJson) { decodeMindmap(note.mindmapJson) }
                                            MindmapCanvasView(nodes = parsed, modifier = Modifier.fillMaxWidth().height(200.dp))
                                        }
                                        note.imagePath?.let { path ->
                                            Spacer(modifier = Modifier.height(10.dp))
                                            // Exact uncropped photo display with tap-to-zoom
                                            AsyncImage(
                                                model = File(path),
                                                contentDescription = "Note Photo",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp)),
                                                contentScale = ContentScale.Fit
                                            )
                                            TextButton(onClick = { fullscreenPhotoPath = path }) {
                                                Text("View Full Exact Photo", color = theme.glow)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (exams.isEmpty()) {
                    Text("No upcoming exams added. Tap + to track an exam.", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(exams, key = { it.id }) { exam ->
                            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(exam.title, style = MaterialTheme.typography.titleSmall, color = IceWhite)
                                        Text("${exam.subject} • ${exam.examDateText}", style = MaterialTheme.typography.bodySmall, color = theme.glow)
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

    if (showCreateFolderDialog) {
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            containerColor = NavySurface,
            title = { Text("New Subject Folder", color = IceWhite) },
            text = {
                OutlinedTextField(
                    value = folderNameInput,
                    onValueChange = { folderNameInput = it },
                    label = { Text("Subject Name (e.g., Physics)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createNoteFolder(folderNameInput)
                    folderNameInput = ""
                    showCreateFolderDialog = false
                }) { Text("Create", color = theme.glow) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) { Text("Cancel", color = SlateMuted) }
            }
        )
    }

    if (showAddNoteDialog && activeFolder != null) {
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            containerColor = NavySurface,
            title = { Text("New Note in ${activeFolder!!.subjectName}", color = IceWhite) },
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
                        border = BorderStroke(1.dp, theme.primary)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = theme.glow)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (selectedImageUri != null) "Exact Photo Attached" else "Attach Exact Photo", color = IceWhite)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addPrivateNote(
                        folderId = activeFolder!!.id,
                        subjectName = activeFolder!!.subjectName,
                        title = noteTitle,
                        content = noteContent,
                        sourceImageUri = selectedImageUri
                    )
                    noteTitle = ""
                    noteContent = ""
                    selectedImageUri = null
                    showAddNoteDialog = false
                }) { Text("Save", color = theme.glow) }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false }) { Text("Cancel", color = SlateMuted) }
            }
        )
    }

    if (showSketchDialog && activeFolder != null) {
        PencilSketchDialog(
            onDismiss = { showSketchDialog = false },
            onSaveBitmap = { title, bmp ->
                viewModel.addDrawingNote(activeFolder!!.id, activeFolder!!.subjectName, title, bmp)
                showSketchDialog = false
            }
        )
    }

    if (showMindmapDialog && activeFolder != null) {
        MindmapCreatorDialog(
            onDismiss = { showMindmapDialog = false },
            onSaveMindmap = { title, json ->
                viewModel.saveMindmapNote(activeFolder!!.id, activeFolder!!.subjectName, title, json)
                showMindmapDialog = false
            }
        )
    }

    if (fullscreenPhotoPath != null) {
        Dialog(
            onDismissRequest = { fullscreenPhotoPath = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(MidnightBg)) {
                AsyncImage(
                    model = File(fullscreenPhotoPath!!),
                    contentDescription = "Full Exact Photo",
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    contentScale = ContentScale.Fit
                )
                IconButton(
                    onClick = { fullscreenPhotoPath = null },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = IceWhite)
                }
            }
        }
    }

    if (showAddExamDialog) {
        AlertDialog(
            onDismissRequest = { showAddExamDialog = false },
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
                    showAddExamDialog = false
                }) { Text("Add", color = theme.glow) }
            },
            dismissButton = {
                TextButton(onClick = { showAddExamDialog = false }) { Text("Cancel", color = SlateMuted) }
            }
        )
    }
}
