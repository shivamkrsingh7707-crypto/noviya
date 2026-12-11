package com.study.tokenapp.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.study.tokenapp.data.local.ChapterStatus
import com.study.tokenapp.data.local.PrivateNoteEntity
import com.study.tokenapp.data.local.StudyDatabase
import com.study.tokenapp.data.local.SyllabusChapterEntity
import com.study.tokenapp.data.local.TokenPreferences
import com.study.tokenapp.data.local.TrackedStudyAppEntity
import com.study.tokenapp.data.remote.LeaderboardEntry
import com.study.tokenapp.data.remote.LeaderboardRepository
import com.study.tokenapp.data.usage.InstalledAppInfo
import com.study.tokenapp.data.usage.UsageStatsHelper
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.study.tokenapp.worker.TokenSyncWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class StudyViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val db = StudyDatabase.getInstance(context)
    private val prefs = TokenPreferences(context)
    private val leaderboardRepo = LeaderboardRepository(context)

    val totalTokens: StateFlow<Long> = prefs.totalTokens
    val displayName: StateFlow<String> = prefs.displayName

    val trackedApps: StateFlow<List<TrackedStudyAppEntity>> = db.trackedAppDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val privateNotes: StateFlow<List<PrivateNoteEntity>> = db.privateNoteDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val syllabusChapters: StateFlow<List<SyllabusChapterEntity>> = db.syllabusDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _hasUsagePermission = MutableStateFlow(UsageStatsHelper.hasUsageAccessPermission(context))
    val hasUsagePermission: StateFlow<Boolean> = _hasUsagePermission.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _todayMinutesByPackage = MutableStateFlow<Map<String, Long>>(emptyMap())
    val todayMinutesByPackage: StateFlow<Map<String, Long>> = _todayMinutesByPackage.asStateFlow()

    private val _isInitialReady = MutableStateFlow(false)
    val isInitialReady: StateFlow<Boolean> = _isInitialReady.asStateFlow()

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
        viewModelScope.launch {
            refreshUsageAndSync()
            _installedApps.value = withContext(Dispatchers.IO) {
                UsageStatsHelper.getLaunchableInstalledApps(context)
            }
            _isInitialReady.value = true
        }
    }

    fun refreshUsageAndSync() {
        viewModelScope.launch(Dispatchers.IO) {
            val granted = UsageStatsHelper.hasUsageAccessPermission(context)
            _hasUsagePermission.value = granted
            if (granted) {
                TokenSyncWorker.syncStudyTokens(context)
                _todayMinutesByPackage.value = UsageStatsHelper.getTodayForegroundMinutesByPackage(context)
            }
        }
    }

    fun openUsageSettings() {
        UsageStatsHelper.openUsageAccessSettings(context)
    }

    fun addStudyApp(appInfo: InstalledAppInfo) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentMinutes = UsageStatsHelper.getTodayForegroundMinutesByPackage(context)[appInfo.packageName] ?: 0L
            db.trackedAppDao().upsert(
                TrackedStudyAppEntity(
                    packageName = appInfo.packageName,
                    appName = appInfo.appName,
                    lastRecordedMinutes = currentMinutes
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

    fun addPrivateNote(title: String, content: String, sourceImageUri: Uri?) {
        if (title.isBlank() && content.isBlank() && sourceImageUri == null) return
        viewModelScope.launch(Dispatchers.IO) {
            val savedImagePath = sourceImageUri?.let { copyImageToPrivateStorage(it) }
            db.privateNoteDao().insert(
                PrivateNoteEntity(
                    title = title.trim().ifEmpty { "Untitled Note" },
                    content = content.trim(),
                    imagePath = savedImagePath
                )
            )
        }
    }

    fun deletePrivateNote(note: PrivateNoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            note.imagePath?.let { path ->
                runCatching { File(path).delete() }
            }
            db.privateNoteDao().delete(note)
        }
    }

    private fun copyImageToPrivateStorage(uri: Uri): String? {
        return runCatching {
            val notesDir = File(context.filesDir, "private_notes_images").apply { mkdirs() }
            val destFile = File(notesDir, "note_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        }.getOrNull()
    }

    fun addChapter(subject: String, chapterTitle: String) {
        if (subject.isBlank() || chapterTitle.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            db.syllabusDao().insert(
                SyllabusChapterEntity(
                    subject = subject.trim(),
                    chapterTitle = chapterTitle.trim()
                )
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
        viewModelScope.launch(Dispatchers.IO) {
            db.syllabusDao().delete(chapter)
        }
    }
}
