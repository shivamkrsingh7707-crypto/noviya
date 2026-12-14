package com.noviya.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.noviya.app.data.local.ChapterStatus
import com.noviya.app.data.local.ExamEntity
import com.noviya.app.data.local.FocusSessionEntity
import com.noviya.app.data.local.NoteFolderEntity
import com.noviya.app.data.local.NoviyaColorPalette
import com.noviya.app.data.local.NoviyaDatabase
import com.noviya.app.data.local.PrivateNoteEntity
import com.noviya.app.data.local.SyllabusChapterEntity
import com.noviya.app.data.local.TokenPreferences
import com.noviya.app.data.local.TrackedStudyAppEntity
import com.noviya.app.data.remote.LeaderboardEntry
import com.noviya.app.data.remote.LeaderboardRepository
import com.noviya.app.data.usage.InstalledAppInfo
import com.noviya.app.data.usage.UsageStatsHelper
import com.noviya.app.worker.TokenSyncWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class NoviyaViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val db = NoviyaDatabase.getInstance(context)
    private val prefs = TokenPreferences(context)
    private val leaderboardRepo = LeaderboardRepository(context)

    val totalTokens: StateFlow<Long> = prefs.totalTokens
    val displayName: StateFlow<String> = prefs.displayName
    val googleEmail: StateFlow<String?> = prefs.googleEmail
    val animationsEnabled: StateFlow<Boolean> = prefs.animationsEnabled
    val liquidGlassEnabled: StateFlow<Boolean> = prefs.liquidGlassEnabled
    val glassIntensity: StateFlow<Float> = prefs.glassIntensity
    val selectedPalette: StateFlow<NoviyaColorPalette> = prefs.selectedPalette

    val trackedApps: StateFlow<List<TrackedStudyAppEntity>> = db.trackedAppDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val focusSessions: StateFlow<List<FocusSessionEntity>> = db.focusSessionDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val noteFolders: StateFlow<List<NoteFolderEntity>> = db.noteFolderDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val privateNotes: StateFlow<List<PrivateNoteEntity>> = db.privateNoteDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val exams: StateFlow<List<ExamEntity>> = db.examDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val syllabusChapters: StateFlow<List<SyllabusChapterEntity>> = db.syllabusDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _hasUsagePermission = MutableStateFlow(UsageStatsHelper.hasUsageAccessPermission(context))
    val hasUsagePermission: StateFlow<Boolean> = _hasUsagePermission.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _todaySecondsByPackage = MutableStateFlow<Map<String, Long>>(emptyMap())
    val todaySecondsByPackage: StateFlow<Map<String, Long>> = _todaySecondsByPackage.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    // FocusX Pomodoro Timer State
    private val _selectedDurationMinutes = MutableStateFlow(25)
    val selectedDurationMinutes: StateFlow<Int> = _selectedDurationMinutes.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(25 * 60L)
    val remainingSeconds: StateFlow<Long> = _remainingSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private val _focusSubject = MutableStateFlow("General Study")
    val focusSubject: StateFlow<String> = _focusSubject.asStateFlow()

    private var timerJob: Job? = null

    val isFirebaseConnected: Boolean
        get() = leaderboardRepo.isFirebaseConfigured()

    @OptIn(ExperimentalCoroutinesApi::class)
    val top20Leaderboard: StateFlow<List<LeaderboardEntry>> = combine(
        displayName,
        totalTokens
    ) { name, tokens -> name to tokens }
        .flatMapLatest { (name, tokens) ->
            leaderboardRepo.observeTop20Leaderboard(name, tokens)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        refreshUsageAndSync()
        viewModelScope.launch(Dispatchers.IO) {
            _installedApps.value = UsageStatsHelper.getLaunchableInstalledApps(context)
        }
    }

    fun signInWithGoogleToken(idToken: String) {
        viewModelScope.launch(Dispatchers.IO) {
            leaderboardRepo.signInWithGoogleIdToken(idToken)
                .onSuccess { (name, email) ->
                    prefs.setGoogleAccount(name, email)
                    leaderboardRepo.syncUserTokens(name, prefs.totalTokens.value)
                    _authMessage.value = "Signed in as $email"
                }
                .onFailure { err ->
                    _authMessage.value = err.message ?: "Google Sign-In failed"
                }
        }
    }

    fun setAuthError(message: String) {
        _authMessage.value = message
    }

    fun signOutGoogle() {
        leaderboardRepo.signOut()
        prefs.setGoogleAccount(null, null)
        _authMessage.value = "Signed out"
    }

    fun setAnimationsEnabled(enabled: Boolean) = prefs.setAnimationsEnabled(enabled)
    fun setLiquidGlassEnabled(enabled: Boolean) = prefs.setLiquidGlassEnabled(enabled)
    fun setGlassIntensity(intensity: Float) = prefs.setGlassIntensity(intensity)
    fun setColorPalette(palette: NoviyaColorPalette) = prefs.setSelectedPalette(palette)

    fun setFocusPreset(minutes: Int) {
        if (_isTimerRunning.value) return
        _selectedDurationMinutes.value = minutes
        _remainingSeconds.value = minutes * 60L
    }

    fun toggleTimer() {
        if (_isTimerRunning.value) pauseTimer() else startTimer()
    }

    private fun startTimer() {
        if (_isTimerRunning.value) return
        _isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (_isTimerRunning.value && _remainingSeconds.value > 0L) {
                delay(1000L)
                _remainingSeconds.value -= 1L
            }
            if (_remainingSeconds.value <= 0L) {
                completeFocusSession()
            }
        }
    }

    private fun pauseTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        pauseTimer()
        _remainingSeconds.value = _selectedDurationMinutes.value * 60L
    }

    private fun completeFocusSession() {
        pauseTimer()
        val mins = _selectedDurationMinutes.value.toLong()
        val earned = mins * UsageStatsHelper.TOKENS_PER_MINUTE
        _remainingSeconds.value = _selectedDurationMinutes.value * 60L

        viewModelScope.launch(Dispatchers.IO) {
            db.focusSessionDao().insert(
                FocusSessionEntity(
                    subject = _focusSubject.value,
                    durationMinutes = mins,
                    tokensEarned = earned
                )
            )
            prefs.addTokensDirect(earned)
            leaderboardRepo.syncUserTokens(prefs.displayName.value, prefs.totalTokens.value)
        }
    }

    fun refreshUsageAndSync() {
        viewModelScope.launch(Dispatchers.IO) {
            val granted = UsageStatsHelper.hasUsageAccessPermission(context)
            _hasUsagePermission.value = granted
            if (granted) {
                TokenSyncWorker.syncStudyTokens(context)
                _todaySecondsByPackage.value = UsageStatsHelper.getTodayForegroundSecondsByPackage(context)
            }
        }
    }

    fun openUsageSettings() {
        UsageStatsHelper.openUsageAccessSettings(context)
    }

    fun addStudyApp(appInfo: InstalledAppInfo) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentSeconds = UsageStatsHelper.getTodayForegroundSecondsByPackage(context)[appInfo.packageName] ?: 0L
            db.trackedAppDao().upsert(
                TrackedStudyAppEntity(
                    packageName = appInfo.packageName,
                    appName = appInfo.appName,
                    lastRecordedSeconds = currentSeconds,
                    totalEarnedSeconds = 0L
                )
            )
            refreshUsageAndSync()
        }
    }

    fun removeStudyApp(app: TrackedStudyAppEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.trackedAppDao().delete(app)
        }
    }

    fun updateDisplayName(newName: String) {
        prefs.setDisplayName(newName)
        viewModelScope.launch(Dispatchers.IO) {
            leaderboardRepo.syncUserTokens(prefs.displayName.value, prefs.totalTokens.value)
        }
    }

    fun createNoteFolder(subjectName: String) {
        if (subjectName.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            db.noteFolderDao().insert(NoteFolderEntity(subjectName = subjectName.trim()))
        }
    }

    fun deleteNoteFolder(folder: NoteFolderEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.noteFolderDao().delete(folder)
        }
    }

    fun addPrivateNote(
        folderId: Long,
        subjectName: String,
        title: String,
        content: String,
        sourceImageUri: Uri?
    ) {
        if (title.isBlank() && content.isBlank() && sourceImageUri == null) return
        viewModelScope.launch(Dispatchers.IO) {
            val savedImagePath = sourceImageUri?.let { copyImageToPrivateStorage(it) }
            db.privateNoteDao().insert(
                PrivateNoteEntity(
                    folderId = folderId,
                    subjectName = subjectName,
                    title = title.trim().ifEmpty { "Untitled Note" },
                    content = content.trim(),
                    imagePath = savedImagePath
                )
            )
        }
    }

    fun addDrawingNote(
        folderId: Long,
        subjectName: String,
        title: String,
        bitmap: Bitmap
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val path = saveBitmapToPrivateStorage(bitmap)
            db.privateNoteDao().insert(
                PrivateNoteEntity(
                    folderId = folderId,
                    subjectName = subjectName,
                    title = title.trim().ifEmpty { "Sketch Note" },
                    content = "Pencil & color sketch",
                    imagePath = path
                )
            )
        }
    }

    fun saveMindmapNote(
        folderId: Long,
        subjectName: String,
        title: String,
        mindmapJson: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            db.privateNoteDao().insert(
                PrivateNoteEntity(
                    folderId = folderId,
                    subjectName = subjectName,
                    title = title.trim().ifEmpty { "Mindmap" },
                    content = "Interactive Mindmap",
                    isMindmap = true,
                    mindmapJson = mindmapJson
                )
            )
        }
    }

    fun deletePrivateNote(note: PrivateNoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            note.imagePath?.let { path -> runCatching { File(path).delete() } }
            db.privateNoteDao().delete(note)
        }
    }

    private fun copyImageToPrivateStorage(uri: Uri): String? {
        return runCatching {
            val notesDir = File(context.filesDir, "private_notes_images").apply { mkdirs() }
            val destFile = File(notesDir, "note_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            }
            destFile.absolutePath
        }.getOrNull()
    }

    private fun saveBitmapToPrivateStorage(bitmap: Bitmap): String? {
        return runCatching {
            val notesDir = File(context.filesDir, "private_notes_images").apply { mkdirs() }
            val destFile = File(notesDir, "sketch_${UUID.randomUUID()}.png")
            destFile.outputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            }
            destFile.absolutePath
        }.getOrNull()
    }

    fun addExam(subject: String, title: String, dateText: String) {
        if (subject.isBlank() || title.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            db.examDao().insert(
                ExamEntity(
                    subject = subject.trim(),
                    title = title.trim(),
                    examDateText = dateText.trim().ifEmpty { "Upcoming" }
                )
            )
        }
    }

    fun deleteExam(exam: ExamEntity) {
        viewModelScope.launch(Dispatchers.IO) { db.examDao().delete(exam) }
    }

    fun addChapter(subject: String, chapterTitle: String) {
        if (subject.isBlank() || chapterTitle.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            db.syllabusDao().insert(
                SyllabusChapterEntity(subject = subject.trim(), chapterTitle = chapterTitle.trim())
            )
        }
    }

    fun cycleChapterStatus(chapter: SyllabusChapterEntity) {
        val nextStatus = when (chapter.status) {
            ChapterStatus.NOT_STARTED -> ChapterStatus.IN_PROGRESS
            ChapterStatus.IN_PROGRESS -> ChapterStatus.COMPLETED
            ChapterStatus.COMPLETED -> ChapterStatus.NOT_STARTED
        }
        viewModelScope.launch(Dispatchers.IO) {
            db.syllabusDao().update(chapter.copy(status = nextStatus))
        }
    }

    fun deleteChapter(chapter: SyllabusChapterEntity) {
        viewModelScope.launch(Dispatchers.IO) { db.syllabusDao().delete(chapter) }
    }
}
