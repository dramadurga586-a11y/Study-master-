package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.repository.StudyRepository
import com.example.data.network.GeminiClient
import com.example.data.network.AiStudyQuizResponse
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class StudyViewModel(
    application: Application,
    private val repository: StudyRepository
) : AndroidViewModel(application) {

    // --- Authentication States ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _signupSuccess = MutableStateFlow<Boolean>(false)
    val signupSuccess: StateFlow<Boolean> = _signupSuccess.asStateFlow()

    // --- Study Content States ---
    val subjects: StateFlow<List<StudySubject>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user ->
            if (user.isAdmin) flowOf(emptyList())
            else repository.getSubjectsByClass(user.targetClass)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSubject = MutableStateFlow<StudySubject?>(null)
    val selectedSubject: StateFlow<StudySubject?> = _selectedSubject.asStateFlow()

    val chapters: StateFlow<List<StudyChapter>> = _selectedSubject
        .filterNotNull()
        .flatMapLatest { subject ->
            repository.getChaptersBySubject(subject.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedChapter = MutableStateFlow<StudyChapter?>(null)
    val selectedChapter: StateFlow<StudyChapter?> = _selectedChapter.asStateFlow()

    val chapterVideos: StateFlow<List<VideoLecture>> = _selectedChapter
        .filterNotNull()
        .flatMapLatest { chapter ->
            repository.getVideosByChapter(chapter.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chapterPdfNotes: StateFlow<List<PdfNotes>> = _selectedChapter
        .filterNotNull()
        .flatMapLatest { chapter ->
            repository.getPdfNotesByChapter(chapter.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Offline Mode States ---
    val offlineVideos: StateFlow<List<VideoLecture>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user ->
            repository.getDownloadedVideos(user.targetClass)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val offlinePdfNotes: StateFlow<List<PdfNotes>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user ->
            repository.getDownloadedPdfNotes(user.targetClass)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active Video Playback Helper States ---
    private val _currentPlayingVideo = MutableStateFlow<VideoLecture?>(null)
    val currentPlayingVideo: StateFlow<VideoLecture?> = _currentPlayingVideo.asStateFlow()

    private val _videoPlaybackSpeed = MutableStateFlow(1.0f)
    val videoPlaybackSpeed: StateFlow<Float> = _videoPlaybackSpeed.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f) // 0 to 1
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

    private val _playbackSeconds = MutableStateFlow(0)
    val playbackSeconds: StateFlow<Int> = _playbackSeconds.asStateFlow()

    private val _playbackIsPlaying = MutableStateFlow(false)
    val playbackIsPlaying: StateFlow<Boolean> = _playbackIsPlaying.asStateFlow()

    val currentVideoDoubts: StateFlow<List<Doubt>> = _currentPlayingVideo
        .flatMapLatest { video ->
            if (video == null) flowOf(emptyList())
            else repository.getDoubtsForUser(_currentUser.value?.id ?: 0)
                .map { doubts -> doubts.filter { it.videoId == video.id } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Dynamic AI Quiz States ---
    private val _activeQuiz = MutableStateFlow<Quiz?>(null)
    val activeQuiz: StateFlow<Quiz?> = _activeQuiz.asStateFlow()

    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    private val _quizGenerationLoading = MutableStateFlow(false)
    val quizGenerationLoading: StateFlow<Boolean> = _quizGenerationLoading.asStateFlow()

    // --- Custom Topic AI Study & Quiz States ---
    private val _customAiStudyQuiz = MutableStateFlow<AiStudyQuizResponse?>(null)
    val customAiStudyQuiz: StateFlow<AiStudyQuizResponse?> = _customAiStudyQuiz.asStateFlow()

    private val _customAiQuizLoading = MutableStateFlow(false)
    val customAiQuizLoading: StateFlow<Boolean> = _customAiQuizLoading.asStateFlow()

    private val _customAiQuizError = MutableStateFlow<String?>(null)
    val customAiQuizError: StateFlow<String?> = _customAiQuizError.asStateFlow()

    // --- Study Goals ---
    val studyGoals: StateFlow<List<StudyGoal>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user ->
            repository.getGoalsForUser(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Announcements & Study Alerts ---
    val announcements: StateFlow<List<Announcement>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user ->
            if (user.isAdmin) repository.getAllAnnouncementsFlow()
            else repository.getAnnouncementsForClass(user.targetClass)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- PMD study timer (Pomodoro Engine) ---
    private val _timerTimeLeft = MutableStateFlow(25 * 60) // 25 minutes
    val timerTimeLeft: StateFlow<Int> = _timerTimeLeft.asStateFlow()

    private val _timerIsRunning = MutableStateFlow(false)
    val timerIsRunning: StateFlow<Boolean> = _timerIsRunning.asStateFlow()

    private var timerJob: Job? = null

    // --- Admin Views & Student Reports ---
    private val _adminSelectedClass = MutableStateFlow("Class 6")
    val adminSelectedClass: StateFlow<String> = _adminSelectedClass.asStateFlow()

    val adminStudentsFlow: StateFlow<List<User>> = _adminSelectedClass
        .flatMapLatest { cls ->
            repository.getStudentsByClassFlow(cls)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminAllVideos: StateFlow<List<VideoLecture>> = repository.getAllVideosFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminAllQuizzes: StateFlow<List<Quiz>> = repository.getAllQuizzesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminAllAttempts: StateFlow<List<QuizAttempt>> = repository.getAllAttemptsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminAllDoubts: StateFlow<List<Doubt>> = repository.getAllDoubtsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Leaderboards
    val classLeaderboard: StateFlow<List<User>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user ->
            repository.getStudentsByClassFlow(user.targetClass).map { students ->
                students.sortedByDescending { it.totalStudyMinutes * 10 + (it.studyStreak * 50) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            // Seeding default homework lectures, subjects, chapters if empty
            repository.seedDefaultDataIfEmpty()
        }
    }

    // --- AUTH ACTIONS ---

    fun login(email: String, prepPw: String, rememberMe: Boolean, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _loginError.value = null
            
            // Bypass verification for standard admin account
            if (email.trim().lowercase() == "admin@studymaster.com" && prepPw == "PAVAN SVSS") {
                val adminUsr = User(id = 9999, name = "Pavan (Admin)", email = "admin@studymaster.com", password = "PAVAN SVSS", targetClass = "All", isAdmin = true)
                _currentUser.value = adminUsr
                onComplete(true)
                return@launch
            }

            val user = repository.getUserByEmail(email.trim())
            if (user != null && user.password == prepPw) {
                _currentUser.value = user.copy(isRemembered = rememberMe)
                repository.checkAndUpdateStreak(user.id)
                repository.updateLastActive(user.id)
                onComplete(true)
            } else {
                _loginError.value = "Invalid study academic credentials."
                onComplete(false)
            }
        }
    }

    fun signup(name: String, email: String, prepPw: String, selectedClass: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _loginError.value = null
            val existing = repository.getUserByEmail(email.trim())
            if (existing != null) {
                _loginError.value = "Email address already registered."
                onComplete(false)
                return@launch
            }

            val newUser = User(
                name = name,
                email = email.trim(),
                password = prepPw,
                targetClass = selectedClass,
                studyStreak = 1
            )
            val newId = repository.insertUser(newUser).toInt()
            _currentUser.value = newUser.copy(id = newId)
            onComplete(true)
        }
    }

    fun logout() {
        _currentUser.value = null
        stopTimer()
    }

    fun resetPassword(email: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(email.trim())
            if (user != null) {
                // Return success for simulation
                onComplete(true)
            } else {
                onComplete(false)
            }
        }
    }

    // --- STUDENT ACTIONS ---

    fun selectSubject(subject: StudySubject) {
        _selectedSubject.value = subject
        _selectedChapter.value = null
    }

    fun selectChapter(chapter: StudyChapter) {
        _selectedChapter.value = chapter
    }

    fun selectVideo(video: VideoLecture) {
        _currentPlayingVideo.value = video
        _playbackProgress.value = video.lastPositionSeconds.toFloat() / video.durationSeconds.toFloat()
        _playbackSeconds.value = video.lastPositionSeconds
        _playbackIsPlaying.value = false
        _videoPlaybackSpeed.value = 1.0f
        
        // Load note taking state
        // Load AI quiz state if completed
    }

    // Simulation play cycle
    fun togglePlayVideo() {
        val isPl = _playbackIsPlaying.value
        _playbackIsPlaying.value = !isPl

        if (!isPl) {
            // Start simulation of progress ticking
            startPlaybackSimulation()
        } else {
            stopPlaybackSimulation()
        }
    }

    private var playbackSimJob: Job? = null
    private fun startPlaybackSimulation() {
        playbackSimJob?.cancel()
        playbackSimJob = viewModelScope.launch {
            val video = _currentPlayingVideo.value ?: return@launch
            val user = _currentUser.value ?: return@launch
            
            while (_playbackIsPlaying.value) {
                delay((1000 / _videoPlaybackSpeed.value).toLong())
                val currSec = _playbackSeconds.value + 1
                if (currSec >= video.durationSeconds) {
                    _playbackSeconds.value = video.durationSeconds
                    _playbackProgress.value = 1.0f
                    _playbackIsPlaying.value = false
                    
                    // Mark completed
                    markVideoCompleted(video)
                    break
                }
                _playbackSeconds.value = currSec
                _playbackProgress.value = currSec.toFloat() / video.durationSeconds.toFloat()
                
                // Save position locally in Room db every 5 ticks
                if (currSec % 5 == 0) {
                    repository.updateVideoLastPosition(video.id, currSec)
                }

                // If watched >= 90%, mark completed automatically
                if (currSec >= (video.durationSeconds * 0.90) && !video.isCompleted) {
                    markVideoCompleted(video)
                }
            }
        }
    }

    private fun stopPlaybackSimulation() {
        playbackSimJob?.cancel()
        val video = _currentPlayingVideo.value ?: return
        viewModelScope.launch {
            repository.updateVideoLastPosition(video.id, _playbackSeconds.value)
        }
    }

    private fun markVideoCompleted(video: VideoLecture) {
        viewModelScope.launch {
            val updatedVideo = video.copy(isCompleted = true, lastPositionSeconds = video.durationSeconds)
            repository.insertVideo(updatedVideo)
            _currentPlayingVideo.value = updatedVideo
            
            // Update users total study hours counter metrics
            val user = _currentUser.value
            if (user != null) {
                // Add lecture duration to study times log
                val mins = (video.durationSeconds / 60L).coerceAtLeast(1)
                repository.recordStudySession(user.id, mins)
                _currentUser.value = repository.getUserById(user.id)
            }

            // Auto Trigger AI generated quiz
            triggerAiQuizForActiveVideo(video.id)
        }
    }

    fun triggerAiQuizForActiveVideo(videoId: Int) {
        viewModelScope.launch {
            _quizGenerationLoading.value = true
            val quiz = repository.triggerAiQuizForVideo(videoId)
            _activeQuiz.value = quiz
            if (quiz != null) {
                val questions = repository.getQuestionsForQuiz(quiz.id)
                _quizQuestions.value = questions
            }
            _quizGenerationLoading.value = false
        }
    }

    fun loadCustomQuiz(quiz: Quiz) {
        viewModelScope.launch {
            _activeQuiz.value = quiz
            val questions = repository.getQuestionsForQuiz(quiz.id)
            _quizQuestions.value = questions
        }
    }

    fun generateStudyAndQuizForTopic(topic: String) {
        viewModelScope.launch {
            if (topic.isBlank()) return@launch
            _customAiQuizLoading.value = true
            _customAiQuizError.value = null
            _customAiStudyQuiz.value = null
            try {
                val response = GeminiClient.generateStudyQuizForTopic(topic)
                _customAiStudyQuiz.value = response
            } catch (e: Exception) {
                _customAiQuizError.value = e.message ?: "Failed to generate study notes and quiz."
            } finally {
                _customAiQuizLoading.value = false
            }
        }
    }

    fun resetCustomStudyQuiz() {
        _customAiStudyQuiz.value = null
        _customAiQuizLoading.value = false
        _customAiQuizError.value = null
    }

    fun submitQuizTry(quiz: Quiz, score: Int, total: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val pct = (score.toDouble() / total.toDouble()) * 100.0
            
            val attempt = QuizAttempt(
                userId = user.id,
                quizId = quiz.id,
                quizTitle = quiz.title,
                score = score,
                totalQuestions = total,
                percentage = pct
            )
            repository.insertQuizAttempt(attempt)
            onComplete()
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _videoPlaybackSpeed.value = speed
    }

    fun toggleBookmarkVideo(videoId: Int, isBk: Boolean) {
        viewModelScope.launch {
            repository.updateVideoBookmark(videoId, isBk)
            _currentPlayingVideo.value?.let {
                if (it.id == videoId) {
                    _currentPlayingVideo.value = it.copy(isBookmarked = isBk)
                }
            }
        }
    }

    fun toggleFavoriteVideo(videoId: Int, isFav: Boolean) {
        viewModelScope.launch {
            repository.updateVideoFavorite(videoId, isFav)
            _currentPlayingVideo.value?.let {
                if (it.id == videoId) {
                    _currentPlayingVideo.value = it.copy(isFavorite = isFav)
                }
            }
        }
    }

    fun downloadVideoOffline(videoId: Int) {
        viewModelScope.launch {
            repository.updateVideoDownloadState(videoId, true)
            _currentPlayingVideo.value?.let {
                if (it.id == videoId) {
                    _currentPlayingVideo.value = it.copy(isDownloaded = true)
                }
            }
        }
    }

    fun downloadNotesOffline(notesId: Int) {
        viewModelScope.launch {
            repository.updatePdfDownloadState(notesId, true)
            // Refresh notes
            _selectedChapter.value?.let {
                selectChapter(it)
            }
        }
    }

    fun postDoubt(question: String) {
        val video = _currentPlayingVideo.value ?: return
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.askDoubt(
                userId = user.id,
                userName = user.name,
                videoId = video.id,
                videoTitle = video.title,
                question = question
            )
        }
    }

    // Study notes taking section
    fun saveVideoStudyNote(videoId: Int, title: String, rawNote: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val studyNote = UserStudyNote(
                userId = user.id,
                videoId = videoId,
                videoTitle = title,
                noteText = rawNote
            )
            repository.insertStudyNote(studyNote)
        }
    }

    // Goals CRUD
    fun addNewStudyGoal(text: String, isWeekly: Boolean) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.addGoal(user.id, text, isWeekly)
        }
    }

    fun toggleGoalComplete(goalId: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleGoal(goalId, isCompleted)
        }
    }

    fun deleteGoal(goalId: Int) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
        }
    }

    // --- POMODORO STUDY TIMER ---

    fun startTimer() {
        if (_timerIsRunning.value) return
        _timerIsRunning.value = true

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerTimeLeft.value > 0 && _timerIsRunning.value) {
                delay(1000)
                val newTime = _timerTimeLeft.value - 1
                _timerTimeLeft.value = newTime

                // Study complete trigger
                if (newTime == 0) {
                    _timerIsRunning.value = false
                    // Track study hours complete
                    _currentUser.value?.let {
                        repository.recordStudySession(it.id, 25L)
                        _currentUser.value = repository.getUserById(it.id)
                    }
                    _timerTimeLeft.value = 25 * 60 // reset
                    break
                }
            }
        }
    }

    fun pauseTimer() {
        _timerIsRunning.value = false
        timerJob?.cancel()
    }

    fun stopTimer() {
        _timerIsRunning.value = false
        timerJob?.cancel()
        _timerTimeLeft.value = 25 * 60
    }

    fun changeTimerDuration(mins: Int) {
        _timerIsRunning.value = false
        timerJob?.cancel()
        _timerTimeLeft.value = mins * 60
    }

    // --- ADMIN PANEL ACTIONS ---

    fun setAdminClassFilter(cls: String) {
        _adminSelectedClass.value = cls
    }

    fun adminCreateSubject(name: String, targetClass: String) {
        viewModelScope.launch {
            repository.insertSubject(name, targetClass)
        }
    }

    fun adminCreateChapter(title: String, subjectId: Int) {
        viewModelScope.launch {
            repository.insertChapter(title, subjectId)
        }
    }

    fun adminCreateVideo(
        title: String,
        url: String,
        concept: String,
        subjectId: Int,
        chapterId: Int,
        targetClass: String
    ) {
        viewModelScope.launch {
            val video = VideoLecture(
                title = title,
                videoUrl = url,
                conceptSummary = concept,
                subjectId = subjectId,
                chapterId = chapterId,
                targetClass = targetClass
            )
            repository.insertVideo(video)
        }
    }

    fun adminCreatePdfNotes(
        title: String,
        content: String,
        fileName: String,
        subjectId: Int,
        chapterId: Int,
        targetClass: String
    ) {
        viewModelScope.launch {
            val notes = PdfNotes(
                title = title,
                content = content,
                fileName = fileName,
                subjectId = subjectId,
                chapterId = chapterId,
                targetClass = targetClass
            )
            repository.insertPdfNotes(notes)
        }
    }

    fun adminCreateQuiz(title: String, chapterId: Int, videoId: Int, targetClass: String): Flow<Long> = flow {
        val qId = repository.insertQuiz(
            Quiz(
                title = title,
                videoId = videoId,
                chapterId = chapterId,
                targetClass = targetClass,
                source = "ADMIN"
            )
        )
        emit(qId)
    }

    fun adminCreateQuizQuestion(quizId: Int, text: String, type: String, options: String, correct: String, explanation: String) {
        viewModelScope.launch {
            val q = QuizQuestion(
                quizId = quizId,
                questionText = text,
                type = type,
                optionsString = options,
                correctAnswer = correct,
                explanation = explanation
            )
            repository.insertQuizQuestion(q)
        }
    }

    fun adminSendAnnouncement(title: String, content: String, targetClass: String) {
        viewModelScope.launch {
            repository.insertAnnouncement(title, content, targetClass)
        }
    }

    fun adminDeleteVideo(id: Int) {
        viewModelScope.launch {
            repository.deleteVideo(id)
        }
    }

    fun adminDeletePdfNotes(id: Int) {
        viewModelScope.launch {
            repository.deletePdfNotes(id)
        }
    }

    // --- Custom AI Quiz Hub State Flows ---
    private val _aiHubQuizLoading = MutableStateFlow(false)
    val aiHubQuizLoading: StateFlow<Boolean> = _aiHubQuizLoading.asStateFlow()

    private val _aiHubStudyMaterial = MutableStateFlow<String?>(null)
    val aiHubStudyMaterial: StateFlow<String?> = _aiHubStudyMaterial.asStateFlow()

    private val _aiHubQuestions = MutableStateFlow<List<com.example.data.network.AiMcqJson>>(emptyList())
    val aiHubQuestions: StateFlow<List<com.example.data.network.AiMcqJson>> = _aiHubQuestions.asStateFlow()

    private val _aiHubTopic = MutableStateFlow("")
    val aiHubTopic: StateFlow<String> = _aiHubTopic.asStateFlow()

    private val _aiHubStep = MutableStateFlow(0) // 0: Input, 1: Study Material, 2: Active Test, 3: Completed Score
    val aiHubStep: StateFlow<Int> = _aiHubStep.asStateFlow()

    private val _aiHubError = MutableStateFlow<String?>(null)
    val aiHubError: StateFlow<String?> = _aiHubError.asStateFlow()

    // Interactive Quiz taking states inside the Hub
    private val _aiHubCurrentQuestionIndex = MutableStateFlow(0)
    val aiHubCurrentQuestionIndex: StateFlow<Int> = _aiHubCurrentQuestionIndex.asStateFlow()

    private val _aiHubScore = MutableStateFlow(0)
    val aiHubScore: StateFlow<Int> = _aiHubScore.asStateFlow()

    private val _aiHubSelectedAnswer = MutableStateFlow<String?>(null)
    val aiHubSelectedAnswer: StateFlow<String?> = _aiHubSelectedAnswer.asStateFlow()

    private val _aiHubIsAnswerSubmitted = MutableStateFlow(false)
    val aiHubIsAnswerSubmitted: StateFlow<Boolean> = _aiHubIsAnswerSubmitted.asStateFlow()

    fun setAiHubTopic(topic: String) {
        _aiHubTopic.value = topic
    }

    fun setAiHubStep(step: Int) {
        _aiHubStep.value = step
    }

    fun aiHubSelectAnswer(answer: String) {
        if (_aiHubIsAnswerSubmitted.value) return
        _aiHubSelectedAnswer.value = answer
    }

    fun aiHubSubmitAnswer() {
        val questions = _aiHubQuestions.value
        val currentIndex = _aiHubCurrentQuestionIndex.value
        if (questions.isEmpty() || currentIndex >= questions.size) return
        
        val selected = _aiHubSelectedAnswer.value ?: return
        val currentQ = questions[currentIndex]
        
        _aiHubIsAnswerSubmitted.value = true
        if (selected == currentQ.correctAnswer) {
            _aiHubScore.value = _aiHubScore.value + 1
        }
    }

    fun aiHubNextQuestion() {
        val questions = _aiHubQuestions.value
        val currentIndex = _aiHubCurrentQuestionIndex.value
        if (questions.isEmpty()) return
        
        if (currentIndex + 1 < questions.size) {
            _aiHubCurrentQuestionIndex.value = currentIndex + 1
            _aiHubSelectedAnswer.value = null
            _aiHubIsAnswerSubmitted.value = false
        } else {
            // Save quiz attempt as custom AI quiz
            viewModelScope.launch {
                val user = _currentUser.value ?: return@launch
                val score = _aiHubScore.value
                val total = questions.size
                val pct = (score.toDouble() / total.toDouble()) * 100.0
                
                // First insert a customized AI Quiz
                val quizId = repository.insertQuiz(
                    Quiz(
                        title = "Custom AI Quiz: ${_aiHubTopic.value}",
                        videoId = 0,
                        chapterId = 0,
                        targetClass = user.targetClass,
                        source = "AI"
                    )
                ).toInt()
                
                // Insert generated questions
                for (q in questions) {
                    repository.insertQuizQuestion(
                        QuizQuestion(
                            quizId = quizId,
                            questionText = q.questionText,
                            type = "MCQ",
                            optionsString = q.options.joinToString("|||"),
                            correctAnswer = q.correctAnswer,
                            explanation = q.explanation
                        )
                    )
                }
                
                // Record attempt
                val attempt = QuizAttempt(
                    userId = user.id,
                    quizId = quizId,
                    quizTitle = "Custom AI Quiz: ${_aiHubTopic.value}",
                    score = score,
                    totalQuestions = total,
                    percentage = pct
                )
                repository.insertQuizAttempt(attempt)
            }
            _aiHubStep.value = 3 // Completed
        }
    }

    fun generateAiQuizForTopic(topic: String) {
        if (topic.trim().isEmpty()) {
            _aiHubError.value = "Please enter a valid study topic!"
            return
        }
        _aiHubError.value = null
        _aiHubQuizLoading.value = true
        _aiHubTopic.value = topic
        
        viewModelScope.launch {
            try {
                val response = com.example.data.network.GeminiClient.generateStudyQuizForTopic(topic)
                _aiHubStudyMaterial.value = response.studyMaterial
                _aiHubQuestions.value = response.questions
                _aiHubCurrentQuestionIndex.value = 0
                _aiHubScore.value = 0
                _aiHubSelectedAnswer.value = null
                _aiHubIsAnswerSubmitted.value = false
                _aiHubStep.value = 1 // Switch to Read & Learn mode
            } catch (e: Exception) {
                _aiHubError.value = "Failed to generate: ${e.message}"
            } finally {
                _aiHubQuizLoading.value = false
            }
        }
    }

    fun resetAiHub() {
        _aiHubStudyMaterial.value = null
        _aiHubQuestions.value = emptyList()
        _aiHubCurrentQuestionIndex.value = 0
        _aiHubScore.value = 0
        _aiHubSelectedAnswer.value = null
        _aiHubIsAnswerSubmitted.value = false
        _aiHubStep.value = 0
        _aiHubError.value = null
    }

    // --- Cloud Sync / Firebase Database States ---
    private val _dbSyncStatus = MutableStateFlow<String>("IDLE") // IDLE, SYNCING, SUCCESS, ERROR
    val dbSyncStatus: StateFlow<String> = _dbSyncStatus.asStateFlow()

    private val _dbSyncMessage = MutableStateFlow<String>("")
    val dbSyncMessage: StateFlow<String> = _dbSyncMessage.asStateFlow()

    private val _lastSyncTime = MutableStateFlow<Long>(0L)
    val lastSyncTime: StateFlow<Long> = _lastSyncTime.asStateFlow()

    fun backupToFirebase() {
        val user = _currentUser.value ?: return
        _dbSyncStatus.value = "SYNCING"
        _dbSyncMessage.value = "Backing up student dashboard profile to Cloud Realtime Database..."
        viewModelScope.launch {
            try {
                val userId = user.id
                val goals = repository.studyDao.getGoalsForUser(userId).first()
                val notes = repository.studyDao.getAllNotesForUser(userId).first()
                val attempts = repository.studyDao.getAttemptsForUser(userId).first()
                val doubts = repository.studyDao.getDoubtsForUser(userId).first()

                val emailKey = com.example.data.network.FirebaseDbClient.sanitizeEmail(user.email)
                val success = com.example.data.network.FirebaseDbClient.backupUserData(
                    emailKey = emailKey,
                    user = user,
                    goals = goals,
                    notes = notes,
                    attempts = attempts,
                    doubts = doubts
                )

                if (success) {
                    _dbSyncStatus.value = "SUCCESS"
                    _dbSyncMessage.value = "Dashboard successfully cached on Firebase Realtime Database!"
                    _lastSyncTime.value = System.currentTimeMillis()
                } else {
                    _dbSyncStatus.value = "ERROR"
                    _dbSyncMessage.value = "Firebase connection failed. Verify network state or Database rules!"
                }
            } catch (e: Exception) {
                _dbSyncStatus.value = "ERROR"
                _dbSyncMessage.value = "Sync Error: ${e.message}"
            }
        }
    }

    fun restoreFromFirebase() {
        val user = _currentUser.value ?: return
        _dbSyncStatus.value = "SYNCING"
        _dbSyncMessage.value = "Streaming remote backup packets from Firebase Realtime Database..."
        viewModelScope.launch {
            try {
                val emailKey = com.example.data.network.FirebaseDbClient.sanitizeEmail(user.email)
                val backupData = com.example.data.network.FirebaseDbClient.restoreUserData(emailKey)

                if (backupData != null) {
                    backupData.user?.let { remoteUser ->
                        val updatedUser = user.copy(
                            studyStreak = remoteUser.studyStreak,
                            totalStudyMinutes = remoteUser.totalStudyMinutes,
                            completedVideosCount = remoteUser.completedVideosCount,
                            lastActiveTime = remoteUser.lastActiveTime
                        )
                        repository.studyDao.insertUser(updatedUser)
                        _currentUser.value = updatedUser
                    }

                    backupData.goals?.let { goals ->
                        for (g in goals) {
                            repository.studyDao.insertGoal(g)
                        }
                    }

                    backupData.notes?.let { notes ->
                        for (n in notes) {
                            repository.studyDao.insertStudyNote(n)
                        }
                    }

                    backupData.attempts?.let { attempts ->
                        for (a in attempts) {
                            repository.studyDao.insertQuizAttempt(a)
                        }
                    }

                    backupData.doubts?.let { doubts ->
                        for (d in doubts) {
                            repository.studyDao.insertDoubt(d)
                        }
                    }

                    _dbSyncStatus.value = "SUCCESS"
                    _dbSyncMessage.value = "Successfully restored study profile from Firebase!"
                    _lastSyncTime.value = System.currentTimeMillis()
                } else {
                    _dbSyncStatus.value = "ERROR"
                    _dbSyncMessage.value = "No existing remote backup study node discovered for ${user.email}."
                }
            } catch (e: Exception) {
                _dbSyncStatus.value = "ERROR"
                _dbSyncMessage.value = "Restore Error: ${e.message}"
            }
        }
    }

    fun uploadSyllabusToFirebase() {
        _dbSyncStatus.value = "SYNCING"
        _dbSyncMessage.value = "Pushing courses, subjects, video-lectures & announcements to Firebase..."
        viewModelScope.launch {
            try {
                val subjects = repository.studyDao.getSubjectsByClassList("Class 6") +
                    repository.studyDao.getSubjectsByClassList("Class 7") +
                    repository.studyDao.getSubjectsByClassList("Class 8") +
                    repository.studyDao.getSubjectsByClassList("Class 9") +
                    repository.studyDao.getSubjectsByClassList("Class 10") +
                    repository.studyDao.getSubjectsByClassList("Intermediate 1st Year") +
                    repository.studyDao.getSubjectsByClassList("Intermediate 2nd Year")
                
                val videos = repository.studyDao.getAllVideos()
                val pdfs = repository.studyDao.getAllPdfNotesFlow().first()
                val announcements = repository.studyDao.getAllAnnouncementsFlow().first()

                val chaptersList = mutableListOf<StudyChapter>()
                for (s in subjects) {
                    chaptersList.addAll(repository.studyDao.getChaptersBySubjectList(s.id))
                }

                val success = com.example.data.network.FirebaseDbClient.uploadSyllabus(
                    subjects = subjects,
                    chapters = chaptersList,
                    videos = videos,
                    pdfs = pdfs,
                    announcements = announcements
                )

                if (success) {
                    _dbSyncStatus.value = "SUCCESS"
                    _dbSyncMessage.value = "Admin Core Syllabus synced & saved to Firebase Realtime Database!"
                    _lastSyncTime.value = System.currentTimeMillis()
                } else {
                    _dbSyncStatus.value = "ERROR"
                    _dbSyncMessage.value = "Syllabus upload rejected by Firebase node."
                }
            } catch (e: Exception) {
                _dbSyncStatus.value = "ERROR"
                _dbSyncMessage.value = "Admin Push Error: ${e.message}"
            }
        }
    }

    fun downloadSyllabusFromFirebase() {
        _dbSyncStatus.value = "SYNCING"
        _dbSyncMessage.value = "Downloading remote course nodes from Firebase database..."
        viewModelScope.launch {
            try {
                val syllabusData = com.example.data.network.FirebaseDbClient.downloadSyllabus()
                if (syllabusData != null) {
                    syllabusData.subjects?.forEach { repository.studyDao.insertSubject(it) }
                    syllabusData.chapters?.forEach { repository.studyDao.insertChapter(it) }
                    syllabusData.videos?.forEach { repository.studyDao.insertVideo(it) }
                    syllabusData.pdfs?.forEach { repository.studyDao.insertPdfNotes(it) }
                    syllabusData.announcements?.forEach { repository.studyDao.insertAnnouncement(it) }

                    _dbSyncStatus.value = "SUCCESS"
                    _dbSyncMessage.value = "Successfully synchronized course syllabus modules from Firebase Cloud!"
                    _lastSyncTime.value = System.currentTimeMillis()
                } else {
                    _dbSyncStatus.value = "ERROR"
                    _dbSyncMessage.value = "No remotebase course syllabus found. Admin must push syllabus first!"
                }
            } catch (e: Exception) {
                _dbSyncStatus.value = "ERROR"
                _dbSyncMessage.value = "Download Error: ${e.message}"
            }
        }
    }

    // --- AI Doubt Solver - Video Explainer & Notes Generator ---
    private val _aiVideoExplanation = MutableStateFlow<String?>(null)
    val aiVideoExplanation: StateFlow<String?> = _aiVideoExplanation.asStateFlow()

    private val _aiVideoExplanationLoading = MutableStateFlow<Boolean>(false)
    val aiVideoExplanationLoading: StateFlow<Boolean> = _aiVideoExplanationLoading.asStateFlow()

    private val _aiVideoNotesResult = MutableStateFlow<String?>(null)
    val aiVideoNotesResult: StateFlow<String?> = _aiVideoNotesResult.asStateFlow()

    private val _aiVideoNotesLoading = MutableStateFlow<Boolean>(false)
    val aiVideoNotesLoading: StateFlow<Boolean> = _aiVideoNotesLoading.asStateFlow()

    private val _saveNoteSuccess = MutableStateFlow<Boolean>(false)
    val saveNoteSuccess: StateFlow<Boolean> = _saveNoteSuccess.asStateFlow()

    private val _isWatchingAd = MutableStateFlow<Boolean>(false)
    val isWatchingAd: StateFlow<Boolean> = _isWatchingAd.asStateFlow()

    private val _adProgressSeconds = MutableStateFlow<Int>(5)
    val adProgressSeconds: StateFlow<Int> = _adProgressSeconds.asStateFlow()

    fun watchAdToUnlock() {
        val user = _currentUser.value ?: return
        _isWatchingAd.value = true
        _adProgressSeconds.value = 5
        viewModelScope.launch {
            for (sec in 5 downTo 1) {
                _adProgressSeconds.value = sec
                kotlinx.coroutines.delay(100L) // Hyper-speed simulation tick
            }
            // Once ad finishes, reset lastAiExplainerTime so they get 1 free use immediately
            val updated = user.copy(lastAiExplainerTime = 0L)
            repository.studyDao.insertUser(updated)
            _currentUser.value = updated
            _isWatchingAd.value = false
            _aiVideoExplanation.value = null
            _aiVideoNotesResult.value = null
        }
    }



    fun bypassCooldownByWatchingAd() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(lastAiExplainerTime = 0L)
            repository.studyDao.insertUser(updated)
            _currentUser.value = updated
        }
    }

    fun explainVideoLecture(video: com.example.data.database.VideoLecture) {
        _aiVideoExplanationLoading.value = true
        _aiVideoExplanation.value = null
        viewModelScope.launch {
            try {
                val explanation = com.example.data.network.GeminiClient.explainVideoWithAi(
                    videoTitle = video.title,
                    conceptSummary = video.conceptSummary
                )
                _aiVideoExplanation.value = explanation
            } catch (e: Exception) {
                _aiVideoExplanation.value = "Failed to generate visual video explanation: ${e.message}"
            } finally {
                _aiVideoExplanationLoading.value = false
            }
        }
    }

    fun generateNotesForVideoLecture(video: com.example.data.database.VideoLecture) {
        _aiVideoNotesLoading.value = true
        _aiVideoNotesResult.value = null
        _saveNoteSuccess.value = false
        viewModelScope.launch {
            try {
                val notes = com.example.data.network.GeminiClient.generateNotesForVideo(
                    videoTitle = video.title,
                    conceptSummary = video.conceptSummary
                )
                _aiVideoNotesResult.value = notes
            } catch (e: Exception) {
                _aiVideoNotesResult.value = "Failed to generate curriculum notebook summary: ${e.message}"
            } finally {
                _aiVideoNotesLoading.value = false
            }
        }
    }

    fun saveGeneratedNotesToLocal(video: com.example.data.database.VideoLecture, notesText: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            try {
                val newNote = com.example.data.database.UserStudyNote(
                    userId = user.id,
                    videoId = video.id,
                    videoTitle = video.title,
                    noteText = notesText,
                    timestamp = System.currentTimeMillis()
                )
                repository.studyDao.insertStudyNote(newNote)
                _saveNoteSuccess.value = true
            } catch (e: Exception) {
                _saveNoteSuccess.value = false
            }
        }
    }

    fun clearAiVideoStates() {
        _aiVideoExplanation.value = null
        _aiVideoExplanationLoading.value = false
        _aiVideoNotesResult.value = null
        _aiVideoNotesLoading.value = false
        _saveNoteSuccess.value = false
    }

    fun clearSyncStatus() {
        _dbSyncStatus.value = "IDLE"
        _dbSyncMessage.value = ""
    }
}

// --- Factory Setup ---

class StudyViewModelFactory(
    private val application: Application,
    private val repository: StudyRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudyViewModel::class.java)) {
            return StudyViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
