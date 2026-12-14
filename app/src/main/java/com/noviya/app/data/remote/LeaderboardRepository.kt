package com.noviya.app.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class LeaderboardEntry(
    val uid: String = "",
    val displayName: String = "Student",
    val tokens: Long = 0L,
    val updatedAt: Long = 0L
)

class LeaderboardRepository(private val context: Context) {

    fun isFirebaseConfigured(): Boolean = FirebaseApp.getApps(context).isNotEmpty()

    fun currentGoogleUserEmail(): String? {
        if (!isFirebaseConfigured()) return null
        return FirebaseAuth.getInstance().currentUser?.email
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<Pair<String, String?>> {
        if (!isFirebaseConfigured()) {
            return Result.failure(IllegalStateException("Add app/google-services.json to enable Google Sign-In"))
        }
        return runCatching {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = FirebaseAuth.getInstance().signInWithCredential(credential).await()
            val user = result.user ?: error("Google sign-in returned null user")
            (user.displayName ?: "Student") to user.email
        }
    }

    fun signOut() {
        if (isFirebaseConfigured()) {
            FirebaseAuth.getInstance().signOut()
        }
    }

    suspend fun syncUserTokens(displayName: String, totalTokens: Long) {
        if (!isFirebaseConfigured()) return
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()
        val payload = mapOf(
            "uid" to uid,
            "displayName" to displayName,
            "tokens" to totalTokens,
            "updatedAt" to System.currentTimeMillis()
        )
        runCatching {
            db.collection(COLLECTION_LEADERBOARD)
                .document(uid)
                .set(payload, SetOptions.merge())
                .await()
        }
    }

    fun observeTop20Leaderboard(
        localDisplayName: String,
        localTokens: Long
    ): Flow<List<LeaderboardEntry>> = callbackFlow {
        if (!isFirebaseConfigured()) {
            trySend(
                listOf(
                    LeaderboardEntry(
                        uid = "local_user",
                        displayName = "$localDisplayName (You - Offline)",
                        tokens = localTokens,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            )
            awaitClose { }
            return@callbackFlow
        }

        val db = FirebaseFirestore.getInstance()
        val listener = db.collection(COLLECTION_LEADERBOARD)
            .orderBy("tokens", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val entries = snapshot.documents.map { doc ->
                    LeaderboardEntry(
                        uid = doc.getString("uid") ?: doc.id,
                        displayName = doc.getString("displayName") ?: "Student",
                        tokens = doc.getLong("tokens") ?: 0L,
                        updatedAt = doc.getLong("updatedAt") ?: 0L
                    )
                }
                trySend(entries)
            }

        awaitClose { listener.remove() }
    }

    companion object {
        private const val COLLECTION_LEADERBOARD = "leaderboard"
    }
}
