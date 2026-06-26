package com.example.data.repository

import com.example.data.database.*
import com.example.data.network.GeminiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudyRepository(val studyDao: StudyDao) {

    // --- Users ---
    suspend fun getUserByEmail(email: String): User? = studyDao.getUserByEmail(email)
    suspend fun getUserById(id: Int): User? = studyDao.getUserById(id)
    fun getAllStudentsFlow(): Flow<List<User>> = studyDao.getAllStudentsFlow()
    suspend fun getAllStudents(): List<User> = studyDao.getAllStudents()
    fun getStudentsByClassFlow(className: String): Flow<List<User>> = studyDao.getStudentsByClassFlow(className)
    suspend fun insertUser(user: User): Long = studyDao.insertUser(user)
    suspend fun updateUser(user: User) = studyDao.updateUser(user)
    suspend fun updateLastActive(userId: Int, now: Long = System.currentTimeMillis()) = studyDao.updateLastActive(userId, now)
    
    suspend fun recordStudySession(userId: Int, extraMinutes: Long) {
        val user = getUserById(userId) ?: return
        val currentMinutes = user.totalStudyMinutes + extraMinutes
        updateUser(user.copy(totalStudyMinutes = currentMinutes, lastActiveTime = System.currentTimeMillis()))
    }

    // --- Daily Streak Calculation ---
    suspend fun checkAndUpdateStreak(userId: Int) {
        val user = getUserById(userId) ?: return
        val lastActive = user.lastActiveTime
        val current = System.currentTimeMillis()

        val formatter = SimpleDateFormat("yyyyMMdd", Locale.US)
        val lastStr = formatter.format(Date(lastActive))
        val curStr = formatter.format(Date(current))

        if (lastStr != curStr) {
            val diffMs = current - lastActive
            val oneDayMs = 24 * 60 * 60 * 1000L
            if (diffMs <= 2 * oneDayMs) {
                // Streak maintained
                val newStreak = user.studyStreak + 1
                studyDao.updateStreak(userId, newStreak, current)
            } else {
                // Streak broken
                studyDao.updateStreak(userId, 1, current)
            }
        } else {
            studyDao.updateLastActive(userId, current)
        }
    }

    // --- Subjects & Chapters ---
    fun getSubjectsByClass(targetClass: String): Flow<List<StudySubject>> = studyDao.getSubjectsByClass(targetClass)
    fun getChaptersBySubject(subjectId: Int): Flow<List<StudyChapter>> = studyDao.getChaptersBySubject(subjectId)
    suspend fun insertSubject(name: String, targetClass: String): Long {
        return studyDao.insertSubject(StudySubject(name = name, targetClass = targetClass))
    }
    suspend fun deleteSubject(id: Int) = studyDao.deleteSubject(id)
    suspend fun insertChapter(title: String, subjectId: Int): Long {
        return studyDao.insertChapter(StudyChapter(title = title, subjectId = subjectId))
    }
    suspend fun deleteChapter(id: Int) = studyDao.deleteChapter(id)

    // --- Video Lectures & PDF Notes ---
    fun getAllVideosFlow(): Flow<List<VideoLecture>> = studyDao.getAllVideosFlow()
    suspend fun getAllVideos(): List<VideoLecture> = studyDao.getAllVideos()
    fun getVideosByChapter(chapterId: Int): Flow<List<VideoLecture>> = studyDao.getVideosByChapter(chapterId)
    suspend fun getVideoById(id: Int): VideoLecture? = studyDao.getVideoById(id)
    suspend fun insertVideo(video: VideoLecture): Long = studyDao.insertVideo(video)
    suspend fun updateVideoDownloadState(id: Int, isDown: Boolean) = studyDao.updateVideoDownloadState(id, isDown)
    suspend fun updateVideoCompleteState(id: Int, comp: Boolean) = studyDao.updateVideoCompleteState(id, comp)
    suspend fun updateVideoLastPosition(id: Int, pos: Int) = studyDao.updateVideoLastPosition(id, pos)
    suspend fun updateVideoBookmark(id: Int, bm: Boolean) = studyDao.updateVideoBookmark(id, bm)
    suspend fun updateVideoFavorite(id: Int, fav: Boolean) = studyDao.updateVideoFavorite(id, fav)
    suspend fun deleteVideo(id: Int) = studyDao.deleteVideo(id)

    fun getPdfNotesByChapter(chapterId: Int): Flow<List<PdfNotes>> = studyDao.getPdfNotesByChapter(chapterId)
    fun getDownloadedVideos(targetClass: String): Flow<List<VideoLecture>> = studyDao.getDownloadedVideos(targetClass)
    fun getDownloadedPdfNotes(targetClass: String): Flow<List<PdfNotes>> = studyDao.getDownloadedPdfNotes(targetClass)
    suspend fun insertPdfNotes(notes: PdfNotes): Long = studyDao.insertPdfNotes(notes)
    suspend fun updatePdfDownloadState(id: Int, isDown: Boolean) = studyDao.updatePdfDownloadState(id, isDown)
    suspend fun deletePdfNotes(id: Int) = studyDao.deletePdfNotes(id)

    // --- Quizzes ---
    suspend fun getQuizForVideo(videoId: Int): Quiz? = studyDao.getQuizForVideo(videoId)
    fun getQuizzesForChapter(chapterId: Int): Flow<List<Quiz>> = studyDao.getQuizzesForChapter(chapterId)
    fun getAllQuizzesFlow(): Flow<List<Quiz>> = studyDao.getAllQuizzesFlow()
    suspend fun insertQuiz(quiz: Quiz): Long = studyDao.insertQuiz(quiz)
    suspend fun deleteQuiz(id: Int) = studyDao.deleteQuiz(id)
    suspend fun getQuestionsForQuiz(quizId: Int): List<QuizQuestion> = studyDao.getQuestionsForQuiz(quizId)
    fun getQuestionsForQuizFlow(quizId: Int): Flow<List<QuizQuestion>> = studyDao.getQuestionsForQuizFlow(quizId)
    suspend fun insertQuizQuestion(q: QuizQuestion): Long = studyDao.insertQuizQuestion(q)

    // --- Smart AI Video Quiz Generation (Auto-generate upon 90% watched) ---
    suspend fun triggerAiQuizForVideo(videoId: Int): Quiz? {
        val video = getVideoById(videoId) ?: return null
        val existingQuiz = getQuizForVideo(videoId)
        if (existingQuiz != null) {
            return existingQuiz
        }

        // Create a new empty AI quiz entry
        val quizId = studyDao.insertQuiz(
            Quiz(
                title = "AI Video Quiz - ${video.title}",
                videoId = videoId,
                chapterId = video.chapterId,
                targetClass = video.targetClass,
                source = "AI"
            )
        ).toInt()

        // Request questions from Gemini API in background thread
        val questions = GeminiClient.generateAiQuiz(video.title, video.conceptSummary, quizId)
        for (q in questions) {
            studyDao.insertQuizQuestion(q)
        }

        return studyDao.getQuizForVideo(videoId)
    }

    // --- Quiz Attempts (Metrics & Progress) ---
    fun getAttemptsForUser(userId: Int): Flow<List<QuizAttempt>> = studyDao.getAttemptsForUser(userId)
    fun getAllAttemptsFlow(): Flow<List<QuizAttempt>> = studyDao.getAllAttemptsFlow()
    suspend fun getAllAttempts(): List<QuizAttempt> = studyDao.getAllAttempts()
    suspend fun insertQuizAttempt(attempt: QuizAttempt): Long = studyDao.insertQuizAttempt(attempt)

    // --- User Study Notes ---
    suspend fun getNoteForVideo(userId: Int, videoId: Int): UserStudyNote? = studyDao.getNoteForVideo(userId, videoId)
    fun getAllNotesForUser(userId: Int): Flow<List<UserStudyNote>> = studyDao.getAllNotesForUser(userId)
    suspend fun insertStudyNote(note: UserStudyNote): Long = studyDao.insertStudyNote(note)

    // --- Doubts & AI Explanations ---
    fun getDoubtsForUser(userId: Int): Flow<List<Doubt>> = studyDao.getDoubtsForUser(userId)
    fun getAllDoubtsFlow(): Flow<List<Doubt>> = studyDao.getAllDoubtsFlow()
    suspend fun askDoubt(userId: Int, userName: String, videoId: Int, videoTitle: String, question: String): Long {
        // Quick locally generated or AI-powered conceptual response
        val aiResponse = generateLocalDoubtExplanation(videoTitle, question)
        val doubt = Doubt(
            userId = userId,
            studentName = userName,
            videoId = videoId,
            videoTitle = videoTitle,
            questionText = question,
            aiResponseText = aiResponse
        )
        return studyDao.insertDoubt(doubt)
    }

    private fun generateLocalDoubtExplanation(topic: String, question: String): String {
        return """
            Hello Scholar! For research regarding '$topic', your query: "$question" has been parsed.
            
            Explanation Concept:
            1. Conceptual Framework: When studying fields like '$topic', the main paradigm requires breaking complex actions into elemental principles.
            2. Core Solution: Ensure you practice foundational exercises and review matching lecture timeline nodes (0:45 to 3:15).
            3. Master Tip: Keep notes on active definitions so that your analytical review maintains clear structural logic.
            
            Continue with your quiz trials to solidifying this learning!
        """.trimIndent()
    }

    // --- Announcements ---
    fun getAnnouncementsForClass(targetClass: String): Flow<List<Announcement>> = studyDao.getAnnouncementsForClass(targetClass)
    fun getAllAnnouncementsFlow(): Flow<List<Announcement>> = studyDao.getAllAnnouncementsFlow()
    suspend fun insertAnnouncement(title: String, content: String, targetClass: String): Long {
        return studyDao.insertAnnouncement(Announcement(title = title, content = content, targetClass = targetClass))
    }

    // --- Daily and Weekly Goals ---
    fun getGoalsForUser(userId: Int): Flow<List<StudyGoal>> = studyDao.getGoalsForUser(userId)
    suspend fun addGoal(userId: Int, text: String, isWeekly: Boolean) {
        studyDao.insertGoal(StudyGoal(userId = userId, goalText = text, isWeekly = isWeekly))
    }
    suspend fun toggleGoal(id: Int, isCompleted: Boolean) = studyDao.updateGoalCompletion(id, isCompleted)
    suspend fun deleteGoal(id: Int) = studyDao.deleteGoal(id)


    // --- DATABASE SEED SYSTEM ---
    suspend fun seedDefaultDataIfEmpty() {
        val checkStudents = studyDao.getAllStudents()
        val checkVideos = studyDao.getAllVideos()
        if (checkVideos.isNotEmpty()) {
            return // Seed already executed
        }

        // 1. Create Admins
        val admin = User(
            name = "Pavan Kumar",
            email = "admin@studymaster.com",
            password = "PAVAN SVSS",
            targetClass = "All",
            isAdmin = true
        )
        studyDao.insertUser(admin)

        // Seed some starter standard classes
        val classes = listOf(
            "Class 6", "Class 7", "Class 8", "Class 9", "Class 10", 
            "Intermediate 1st Year", "Intermediate 2nd Year"
        )

        val subjectMap = mapOf(
            "Class 6" to listOf("Maths", "Science", "English", "Social"),
            "Class 7" to listOf("Maths", "Science", "English", "Social"),
            "Class 10" to listOf("Maths", "Physics", "Chemistry", "Biology", "Social"),
            "Intermediate 1st Year" to listOf("Maths 1A", "Maths 2A", "Physics", "Chemistry"),
            "Intermediate 2nd Year" to listOf("Maths 1B", "Maths 2B", "Physics", "Chemistry")
        )

        for (cls in classes) {
            val subs = subjectMap[cls] ?: listOf("Maths", "General Science")
            for (subName in subs) {
                val subId = studyDao.insertSubject(StudySubject(name = subName, targetClass = cls)).toInt()
                
                // Chapter 1
                val ch1Id = studyDao.insertChapter(StudyChapter(title = "Chapter 1: Foundations & Axioms", subjectId = subId)).toInt()
                // Chapter 2
                val ch2Id = studyDao.insertChapter(StudyChapter(title = "Chapter 2: Dynamic Principles", subjectId = subId)).toInt()

                // Insert dynamic video lectures for ch1
                val v1Id = studyDao.insertVideo(
                    VideoLecture(
                        title = "$subName - 1.1 Introductory Axioms",
                        videoUrl = "https://www.w3schools.com/html/mov_bbb.mp4",
                        durationSeconds = 180,
                        conceptSummary = "Introductory axioms define standard parameters for operations inside $subName curriculum studies.",
                        subjectId = subId,
                        chapterId = ch1Id,
                        targetClass = cls
                    )
                ).toInt()

                val v2Id = studyDao.insertVideo(
                    VideoLecture(
                        title = "$subName - 1.2 Mathematical Proofs & Methods",
                        videoUrl = "https://www.w3schools.com/html/movie.mp4",
                        durationSeconds = 240,
                        conceptSummary = "Detailed review of proof methodology and experimental setups supporting study in $subName.",
                        subjectId = subId,
                        chapterId = ch1Id,
                        targetClass = cls
                    )
                ).toInt()

                // Dynamic PDF notes for ch1
                studyDao.insertPdfNotes(
                    PdfNotes(
                        title = "$subName axioms checklist reference note",
                        content = "These revision notes summary covers standard formula equations, definitions, and problem matrices in $subName.",
                        fileName = "${subName.lowercase()}_axioms_notes.pdf",
                        subjectId = subId,
                        chapterId = ch1Id,
                        targetClass = cls
                    )
                )

                // Insert quizzes for ch1
                val quizId = studyDao.insertQuiz(
                    Quiz(
                        title = "Chapter Quiz - $subName Chapters",
                        chapterId = ch1Id,
                        targetClass = cls,
                        source = "ADMIN"
                    )
                ).toInt()

                studyDao.insertQuizQuestion(
                    QuizQuestion(
                        quizId = quizId,
                        questionText = "Which study resource is considered primary for active review in $subName?",
                        type = "MCQ",
                        optionsString = "Interactive Lecture Videos|||Passive Copying|||Ignoring Chapter Quizzes|||Rote learning without understanding",
                        correctAnswer = "Interactive Lecture Videos",
                        explanation = "High-fidelity video lectures support modern retention strategies significantly!"
                    )
                )
                
                studyDao.insertQuizQuestion(
                    QuizQuestion(
                        quizId = quizId,
                        questionText = "Revision summaries and download caches are available for complete offline reading inside the Study Master app.",
                        type = "TF",
                        optionsString = "True|||False",
                        correctAnswer = "True",
                        explanation = "Study Master implements an robust offline database cache for notes and lectures."
                    )
                )
            }
        }

        // Insert initial global announcements
        studyDao.insertAnnouncement(
            Announcement(
                title = "Welcome Scholars!",
                content = "Welcome to Study Master. Set study goals, complete video lectures, and clear AI quizzes to build streaks!",
                targetClass = "All"
            )
        )
    }
}
