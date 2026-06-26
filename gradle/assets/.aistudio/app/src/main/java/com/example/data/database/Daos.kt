package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    // --- Users ---
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): User?

    @Query("SELECT * FROM users WHERE isAdmin = 0")
    fun getAllStudentsFlow(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE isAdmin = 0")
    suspend fun getAllStudents(): List<User>

    @Query("SELECT * FROM users WHERE targetClass = :targetClass AND isAdmin = 0")
    fun getStudentsByClassFlow(targetClass: String): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE users SET lastActiveTime = :now WHERE id = :userId")
    suspend fun updateLastActive(userId: Int, now: Long)

    @Query("UPDATE users SET studyStreak = :streak, lastActiveTime = :now WHERE id = :userId")
    suspend fun updateStreak(userId: Int, streak: Int, now: Long)


    // --- Subjects ---
    @Query("SELECT * FROM subjects WHERE targetClass = :targetClass")
    fun getSubjectsByClass(targetClass: String): Flow<List<StudySubject>>

    @Query("SELECT * FROM subjects WHERE targetClass = :targetClass")
    suspend fun getSubjectsByClassList(targetClass: String): List<StudySubject>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(sub: StudySubject): Long

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteSubject(id: Int)


    // --- Chapters ---
    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId")
    fun getChaptersBySubject(subjectId: Int): Flow<List<StudyChapter>>

    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId")
    suspend fun getChaptersBySubjectList(subjectId: Int): List<StudyChapter>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: StudyChapter): Long

    @Query("DELETE FROM chapters WHERE id = :id")
    suspend fun deleteChapter(id: Int)


    // --- Video Lectures ---
    @Query("SELECT * FROM video_lectures WHERE targetClass = :targetClass")
    fun getAllVideosForClass(targetClass: String): Flow<List<VideoLecture>>

    @Query("SELECT * FROM video_lectures WHERE chapterId = :chapterId")
    fun getVideosByChapter(chapterId: Int): Flow<List<VideoLecture>>

    @Query("SELECT * FROM video_lectures WHERE isDownloaded = 1 AND targetClass = :targetClass")
    fun getDownloadedVideos(targetClass: String): Flow<List<VideoLecture>>

    @Query("SELECT * FROM video_lectures")
    fun getAllVideosFlow(): Flow<List<VideoLecture>>

    @Query("SELECT * FROM video_lectures")
    suspend fun getAllVideos(): List<VideoLecture>

    @Query("SELECT * FROM video_lectures WHERE id = :id LIMIT 1")
    suspend fun getVideoById(id: Int): VideoLecture?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: VideoLecture): Long

    @Query("UPDATE video_lectures SET isDownloaded = :isDown WHERE id = :id")
    suspend fun updateVideoDownloadState(id: Int, isDown: Boolean)

    @Query("UPDATE video_lectures SET isCompleted = :comp WHERE id = :id")
    suspend fun updateVideoCompleteState(id: Int, comp: Boolean)

    @Query("UPDATE video_lectures SET lastPositionSeconds = :pos WHERE id = :id")
    suspend fun updateVideoLastPosition(id: Int, pos: Int)

    @Query("UPDATE video_lectures SET isBookmarked = :bm WHERE id = :id")
    suspend fun updateVideoBookmark(id: Int, bm: Boolean)

    @Query("UPDATE video_lectures SET isFavorite = :fav WHERE id = :id")
    suspend fun updateVideoFavorite(id: Int, fav: Boolean)

    @Query("DELETE FROM video_lectures WHERE id = :id")
    suspend fun deleteVideo(id: Int)


    // --- PDF Notes ---
    @Query("SELECT * FROM pdf_notes WHERE chapterId = :chapterId")
    fun getPdfNotesByChapter(chapterId: Int): Flow<List<PdfNotes>>

    @Query("SELECT * FROM pdf_notes WHERE isDownloaded = 1 AND targetClass = :targetClass")
    fun getDownloadedPdfNotes(targetClass: String): Flow<List<PdfNotes>>

    @Query("SELECT * FROM pdf_notes")
    fun getAllPdfNotesFlow(): Flow<List<PdfNotes>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPdfNotes(notes: PdfNotes): Long

    @Query("UPDATE pdf_notes SET isDownloaded = :isDown WHERE id = :id")
    suspend fun updatePdfDownloadState(id: Int, isDown: Boolean)

    @Query("DELETE FROM pdf_notes WHERE id = :id")
    suspend fun deletePdfNotes(id: Int)


    // --- Quizzes & Questions ---
    @Query("SELECT * FROM quizzes WHERE videoId = :videoId LIMIT 1")
    suspend fun getQuizForVideo(videoId: Int): Quiz?

    @Query("SELECT * FROM quizzes WHERE chapterId = :chapterId")
    fun getQuizzesForChapter(chapterId: Int): Flow<List<Quiz>>

    @Query("SELECT * FROM quizzes")
    fun getAllQuizzesFlow(): Flow<List<Quiz>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuiz(quiz: Quiz): Long

    @Query("DELETE FROM quizzes WHERE id = :id")
    suspend fun deleteQuiz(id: Int)

    @Query("SELECT * FROM quiz_questions WHERE quizId = :quizId")
    suspend fun getQuestionsForQuiz(quizId: Int): List<QuizQuestion>

    @Query("SELECT * FROM quiz_questions WHERE quizId = :quizId")
    fun getQuestionsForQuizFlow(quizId: Int): Flow<List<QuizQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestion(q: QuizQuestion): Long

    @Query("DELETE FROM quiz_questions WHERE quizId = :quizId")
    suspend fun deleteQuestionsForQuiz(quizId: Int)


    // --- Quiz Attempts (History & Reports) ---
    @Query("SELECT * FROM quiz_attempts WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAttemptsForUser(userId: Int): Flow<List<QuizAttempt>>

    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    fun getAllAttemptsFlow(): Flow<List<QuizAttempt>>

    @Query("SELECT * FROM quiz_attempts")
    suspend fun getAllAttempts(): List<QuizAttempt>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttempt): Long


    // --- Study Notes ---
    @Query("SELECT * FROM study_notes WHERE userId = :userId AND videoId = :videoId LIMIT 1")
    suspend fun getNoteForVideo(userId: Int, videoId: Int): UserStudyNote?

    @Query("SELECT * FROM study_notes WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllNotesForUser(userId: Int): Flow<List<UserStudyNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyNote(note: UserStudyNote): Long


    // --- Doubts ---
    @Query("SELECT * FROM doubts WHERE userId = :userId ORDER BY timestamp DESC")
    fun getDoubtsForUser(userId: Int): Flow<List<Doubt>>

    @Query("SELECT * FROM doubts ORDER BY timestamp DESC")
    fun getAllDoubtsFlow(): Flow<List<Doubt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubt(doubt: Doubt): Long


    // --- Announcements ---
    @Query("SELECT * FROM announcements WHERE targetClass = :targetClass OR targetClass = 'All' ORDER BY timestamp DESC")
    fun getAnnouncementsForClass(targetClass: String): Flow<List<Announcement>>

    @Query("SELECT * FROM announcements ORDER BY timestamp DESC")
    fun getAllAnnouncementsFlow(): Flow<List<Announcement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: Announcement): Long


    // --- Study Goals ---
    @Query("SELECT * FROM study_goals WHERE userId = :userId ORDER BY id DESC")
    fun getGoalsForUser(userId: Int): Flow<List<StudyGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: StudyGoal): Long

    @Query("UPDATE study_goals SET isCompleted = :comp WHERE id = :id")
    suspend fun updateGoalCompletion(id: Int, comp: Boolean)

    @Query("DELETE FROM study_goals WHERE id = :id")
    suspend fun deleteGoal(id: Int)

    // --- Pomodoro Sessions ---
    @Query("SELECT * FROM pomodoro_sessions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getPomodoroSessionsForUser(userId: Int): Flow<List<PomodoroSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPomodoroSession(session: PomodoroSession): Long

    @Query("DELETE FROM pomodoro_sessions WHERE userId = :userId")
    suspend fun clearPomodoroSessionsForUser(userId: Int)
}
