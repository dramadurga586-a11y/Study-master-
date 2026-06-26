package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val password: String,
    val targetClass: String, // Class 6, Class 7, Class 8, Class 9, Class 10, Intermediate 1st Year, Intermediate 2nd Year
    val studyStreak: Int = 1,
    val lastActiveTime: Long = System.currentTimeMillis(),
    val totalStudyMinutes: Long = 0,
    val completedVideosCount: Int = 0,
    val isRemembered: Boolean = false,
    val isAdmin: Boolean = false,
    val isPremium: Boolean = false,
    val lastAiExplainerTime: Long = 0L
)

@Entity(tableName = "subjects")
data class StudySubject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val targetClass: String
)

@Entity(tableName = "chapters")
data class StudyChapter(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subjectId: Int
)

@Entity(tableName = "video_lectures")
data class VideoLecture(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val videoUrl: String,
    val durationSeconds: Int = 300, // default 5 mins
    val conceptSummary: String = "",
    val subjectId: Int,
    val chapterId: Int,
    val targetClass: String,
    val isDownloaded: Boolean = false,
    val isCompleted: Boolean = false,
    val isBookmarked: Boolean = false,
    val isFavorite: Boolean = false,
    val lastPositionSeconds: Int = 0
)

@Entity(tableName = "pdf_notes")
data class PdfNotes(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String = "",
    val fileName: String = "",
    val subjectId: Int,
    val chapterId: Int,
    val targetClass: String,
    val isDownloaded: Boolean = false
)

@Entity(tableName = "quizzes")
data class Quiz(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val videoId: Int = 0, // 0 if chapter level
    val chapterId: Int,
    val targetClass: String = "",
    val source: String = "ADMIN" // "ADMIN" or "AI"
)

@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val quizId: Int,
    val questionText: String,
    val type: String, // "MCQ", "TF" (True/False), "FILL" (Fill in blanks), "SHORT" (Short answer)
    val optionsString: String = "", // separated by |||
    val correctAnswer: String,
    val explanation: String = ""
) {
    fun getOptions(): List<String> {
        if (optionsString.isEmpty()) return emptyList()
        return optionsString.split("|||")
    }
}

@Entity(tableName = "quiz_attempts")
data class QuizAttempt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val quizId: Int,
    val quizTitle: String,
    val score: Int,
    val totalQuestions: Int,
    val percentage: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_notes")
data class UserStudyNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val videoId: Int,
    val videoTitle: String,
    val noteText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "doubts")
data class Doubt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val studentName: String,
    val videoId: Int,
    val videoTitle: String,
    val questionText: String,
    val aiResponseText: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "announcements")
data class Announcement(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val targetClass: String, // "All" or a specific class
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_goals")
data class StudyGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val goalText: String,
    val isCompleted: Boolean = false,
    val isWeekly: Boolean = false, // false = daily, true = weekly
    val dateString: String = "" // YYYY-MM-DD
)

@Entity(tableName = "pomodoro_sessions")
data class PomodoroSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis()
)
