package com.example.data.network

import android.util.Log
import com.example.BuildConfig
import com.example.data.database.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

// --- JSON Wrapper Models representing the synchronized data ---

data class UserBackupData(
    val user: User?,
    val goals: List<StudyGoal>?,
    val notes: List<UserStudyNote>?,
    val attempts: List<QuizAttempt>?,
    val doubts: List<Doubt>?
)

data class CourseSyllabusData(
    val subjects: List<StudySubject>?,
    val chapters: List<StudyChapter>?,
    val videos: List<VideoLecture>?,
    val pdfs: List<PdfNotes>?,
    val announcements: List<Announcement>?
)

object FirebaseDbClient {
    private const val TAG = "FirebaseDbClient"
    
    // Fallback to the requested database URL if clean BuildConfig fails
    private val BASE_URL: String
        get() {
            val url = try {
                BuildConfig.FIREBASE_DB_URL
            } catch (e: Exception) {
                "https://study-master-272b3-default-rtdb.firebaseio.com/"
            }
            return if (url.endsWith("/")) url else "$url/"
        }

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.HEADERS
        })
        .build()

    /**
     * Backup all student specific data under the student Node in Firebase.
     * Path: BASE_URL/students/<userId>.json
     */
    suspend fun backupUserData(
        emailKey: String, // sanitized email
        user: User,
        goals: List<StudyGoal>,
        notes: List<UserStudyNote>,
        attempts: List<QuizAttempt>,
        doubts: List<Doubt>
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val endpoint = "${BASE_URL}students/$emailKey.json"
            val backupData = UserBackupData(user, goals, notes, attempts, doubts)
            val adapter = moshi.adapter(UserBackupData::class.java)
            val jsonPayload = adapter.toJson(backupData)

            val request = Request.Builder()
                .url(endpoint)
                .put(jsonPayload.toRequestBody("application/json".toMediaType()))
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Log.d(TAG, "User data successfully backed up to Firebase URL: $endpoint")
                    true
                } else {
                    Log.e(TAG, "Failed User backup to Firebase: ${response.code} ${response.message}")
                    false
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error performing user backup to Firebase Realtime Database", e)
            false
        }
    }

    /**
     * Restore all student specific data from Firebase.
     * Path: BASE_URL/students/<userId>.json
     */
    suspend fun restoreUserData(emailKey: String): UserBackupData? = withContext(Dispatchers.IO) {
        try {
            val endpoint = "${BASE_URL}students/$emailKey.json"
            val request = Request.Builder()
                .url(endpoint)
                .get()
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string()
                    if (!bodyString.isNullOrEmpty() && bodyString != "null") {
                        val adapter = moshi.adapter(UserBackupData::class.java)
                        adapter.fromJson(bodyString)
                    } else {
                        Log.w(TAG, "No remote backup data found or empty node for student: $emailKey")
                        null
                    }
                } else {
                    Log.e(TAG, "Failed user restore from Firebase: ${response.code}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error performing user restore from Firebase Realtime Database", e)
            null
        }
    }

    /**
     * Backup/Upload syllabus modules.
     * Path: BASE_URL/syllabus.json
     */
    suspend fun uploadSyllabus(
        subjects: List<StudySubject>,
        chapters: List<StudyChapter>,
        videos: List<VideoLecture>,
        pdfs: List<PdfNotes>,
        announcements: List<Announcement>
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val endpoint = "${BASE_URL}syllabus.json"
            val syllabusData = CourseSyllabusData(subjects, chapters, videos, pdfs, announcements)
            val adapter = moshi.adapter(CourseSyllabusData::class.java)
            val jsonPayload = adapter.toJson(syllabusData)

            val request = Request.Builder()
                .url(endpoint)
                .put(jsonPayload.toRequestBody("application/json".toMediaType()))
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Log.d(TAG, "Admin syllabus modules uploaded to Firebase")
                    true
                } else {
                    Log.e(TAG, "Failed syllabus upload to Firebase: ${response.code}")
                    false
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error performing syllabus upload to Firebase Database", e)
            false
        }
    }

    /**
     * Download syllabus modules.
     * Path: BASE_URL/syllabus.json
     */
    suspend fun downloadSyllabus(): CourseSyllabusData? = withContext(Dispatchers.IO) {
        try {
            val endpoint = "${BASE_URL}syllabus.json"
            val request = Request.Builder()
                .url(endpoint)
                .get()
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string()
                    if (!bodyString.isNullOrEmpty() && bodyString != "null") {
                        val adapter = moshi.adapter(CourseSyllabusData::class.java)
                        adapter.fromJson(bodyString)
                    } else {
                        Log.w(TAG, "No syllabus data found on Firebase Database")
                        null
                    }
                } else {
                    Log.e(TAG, "Failed downloading syllabus: ${response.code}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading syllabus from Firebase Realtime Database", e)
            null
        }
    }

    /**
     * Sanitizes email so it can be a valid Firebase Realtime Database node key.
     * (Replaces '.' with '_', and keeps only lower-case alphanum/underscore).
     */
    fun sanitizeEmail(email: String): String {
        return email.replace(".", "_")
            .replace("@", "_")
            .replace("#", "_")
            .replace("$", "_")
            .replace("[", "_")
            .replace("]", "_")
            .lowercase()
    }

    /**
     * Get Firebase URL configured in the Client
     */
    fun getFirebaseUrl(): String {
        return BASE_URL
    }
}
