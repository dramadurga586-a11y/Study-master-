package com.example.data.network

import com.example.BuildConfig
import com.example.data.database.QuizQuestion
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import java.util.UUID

// --- REST Gemini Request/Response Models ---

data class Part(val text: String? = null)
data class Content(val parts: List<Part>)

data class ResponseFormatText(val mimeType: String)
data class ResponseFormat(val text: ResponseFormatText? = null)

data class GenerationConfig(
    val responseFormat: ResponseFormat? = null,
    val temperature: Float? = null
)

data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

data class Candidate(val content: Content)
data class GenerateContentResponse(val candidates: List<Candidate>?)

// --- Retrofit API Service ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

// --- Dynamic AI Model Parser helper classes ---

data class QuizQuestionJson(
    val questionText: String,
    val type: String, // "MCQ", "TF", "FILL", "SHORT"
    val options: List<String>?,
    val correctAnswer: String,
    val explanation: String?
)

data class AiMcqJson(
    val questionText: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String
)

data class AiStudyQuizResponse(
    val studyMaterial: String,
    val questions: List<AiMcqJson>
)

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val service: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    /**
     * Generates a structural AI-powered quiz for a video completed by the student.
     * Extracts concept data summaries dynamically.
     */
    suspend fun generateAiQuiz(
        videoTitle: String,
        conceptSummary: String,
        quizId: Int
    ): List<QuizQuestion> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            // Key is empty or placeholder, fall back to robust local simulation
            return@withContext getFallbackQuiz(videoTitle, conceptSummary, quizId)
        }

        val prompt = """
            Create an academic quiz matching the topic: "$videoTitle".
            Details: "$conceptSummary".
            Generate exactly 5 questions of various types:
            - "MCQ" (Multiple Choice Question, must provide 4 options in raw text)
            - "TF" (True or False, return options: ["True", "False"])
            - "FILL" (Fill in the blanks)
            - "SHORT" (Short answer, keep answer brief)

            Return ONLY a raw JSON array of objects without any markdown wrappers or backticks. Format:
            [
              {
                "questionText": "Question description",
                "type": "MCQ",
                "options": ["A", "B", "C", "D"],
                "correctAnswer": "A",
                "explanation": "Why A is correct"
              }
            ]
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(
                responseFormat = ResponseFormat(text = ResponseFormatText(mimeType = "application/json")),
                temperature = 0.4f
            ),
            systemInstruction = Content(parts = listOf(Part(text = "You are Study Master AI. You generate high-quality academic questions with clear correct feedback.")))
        )

        try {
            val response = service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!jsonText.isNullOrEmpty()) {
                val listType = Types.newParameterizedType(List::class.java, QuizQuestionJson::class.java)
                val adapter = moshi.adapter<List<QuizQuestionJson>>(listType)
                val parsedQuestions = adapter.fromJson(jsonText)
                if (!parsedQuestions.isNullOrEmpty()) {
                    return@withContext parsedQuestions.map {
                        QuizQuestion(
                            quizId = quizId,
                            questionText = it.questionText,
                            type = it.type,
                            optionsString = it.options?.joinToString("|||") ?: "",
                            correctAnswer = it.correctAnswer,
                            explanation = it.explanation ?: "Verified correct academic answer."
                        )
                    }
                }
            }
            return@withContext getFallbackQuiz(videoTitle, conceptSummary, quizId)
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext getFallbackQuiz(videoTitle, conceptSummary, quizId)
        }
    }

    private fun getFallbackQuiz(videoTitle: String, concept: String, quizId: Int): List<QuizQuestion> {
        val summary = if (concept.isEmpty()) "academic lecture" else concept
        return listOf(
            QuizQuestion(
                quizId = quizId,
                questionText = "Which core concept is primarily outlined in the study material for '$videoTitle'?",
                type = "MCQ",
                optionsString = "$videoTitle Foundations|||Basic Glossary Definitions|||Introductory Overview Research|||Historical Anecdotes",
                correctAnswer = "$videoTitle Foundations",
                explanation = "The material centers mostly around core structural principles of $videoTitle."
            ),
            QuizQuestion(
                quizId = quizId,
                questionText = "State whether the following claim is correct: '$videoTitle' principles are crucial for deep mastery of this curriculum.",
                type = "TF",
                optionsString = "True|||False",
                correctAnswer = "True",
                explanation = "Continuous practice and conceptual testing is key to complete curriculum comprehension."
            ),
            QuizQuestion(
                quizId = quizId,
                questionText = "Complete the statement: The study of '$videoTitle' equips students with advanced skills in ________.",
                type = "FILL",
                optionsString = "",
                correctAnswer = "Critical Thinking",
                explanation = "A primary goal of '$videoTitle' is developing analytic reasoning."
            ),
            QuizQuestion(
                quizId = quizId,
                questionText = "According to the details '$summary', what is the immediate practical value of this subject?",
                type = "SHORT",
                optionsString = "",
                correctAnswer = "Applied problem solving on target exercises.",
                explanation = "Theoretical understanding provides scaffolding for active school assignments."
            ),
            QuizQuestion(
                quizId = quizId,
                questionText = "Under standard conditions, which of the following best represents the optimal approach to learn '$videoTitle'?",
                type = "MCQ",
                optionsString = "Active recollection & conceptual testing|||Passive watching repeatedly|||Ignoring challenging concepts|||Cramming right before tests",
                correctAnswer = "Active recollection & conceptual testing",
                explanation = "Science proves active testing increases study retention significantly!"
            )
        )
    }

    /**
     * Generates comprehensive study material notes and 5 structured multiple-choice questions on any topic.
     */
    suspend fun generateStudyQuizForTopic(topic: String): AiStudyQuizResponse = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            return@withContext getFallbackStudyAndQuiz(topic)
        }

        val prompt = """
            Create a highly informative study guide and a matching multiple-choice quiz for the topic: "$topic".
            
            First, generate high-quality academic study materials/summaries with clear explanations, background concepts, and helpful bullet lists on this topic.
            Follow that by generating exactly 5 multiple-choice questions (MCQs). Each question must have exactly 4 distinct options, a clear correct answer (which must match one of the options verbatim), and a detailed explanation of why that option is correct.
            
            Return ONLY a raw JSON object with the following fields:
            {
              "studyMaterial": "A detailed, well-structured educational summary/guide on $topic formatted in clear markdown headers and bullet points. Make it detailed, clear, and comprehensive.",
              "questions": [
                {
                  "questionText": "An academic question assessing deep understanding of $topic.",
                  "options": ["A", "B", "C", "D"],
                  "correctAnswer": "A",
                  "explanation": "A complete explanation of why A is correct."
                }
              ]
            }
            
            Make sure the JSON is perfectly valid and has no trailing commas or extra tags. Do NOT wrap it in any comments or markdown ```json ... ``` blocks.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(
                responseFormat = ResponseFormat(text = ResponseFormatText(mimeType = "application/json")),
                temperature = 0.5f
            ),
            systemInstruction = Content(parts = listOf(Part(text = "You are Study Master AI. You generate rich educational content and high-quality academic multiple-choice quizzes with detailed feedback.")))
        )

        try {
            val response = service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!jsonText.isNullOrEmpty()) {
                val adapter = moshi.adapter(AiStudyQuizResponse::class.java)
                val parsed = adapter.fromJson(jsonText)
                if (parsed != null && parsed.questions.isNotEmpty()) {
                    return@withContext parsed
                }
            }
            return@withContext getFallbackStudyAndQuiz(topic)
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext getFallbackStudyAndQuiz(topic)
        }
    }

    /**
     * AI Doubt Solver - Explains the concept of a video lecture and details.
     */
    suspend fun explainVideoWithAi(videoTitle: String, conceptSummary: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            return@withContext """
                |📚 **[$videoTitle] - AI Conceptual Lesson Explanation** (Fallback Mode)
                |
                |Here is a comprehensive breakdown of the video topic: **$videoTitle**.
                |
                |### 1. Key Learning Objectives
                |Based on the lesson's outline, this video focuses on:
                |- Underlying basic structures, principles, or formulas shown in the standard lecture.
                |- Core takeaways described in: *${if (conceptSummary.isEmpty()) "General academic textbook" else conceptSummary}*.
                |- Translating technical definitions into conceptual patterns.
                |
                |### 2. Detailed Conceptual Flow
                |- **Deconstructing the Core Problem:** Break the lesson into smaller digestible units.
                |- **Applying Direct Exercises:** Attempt practical problems immediately to build strong neural pathways.
                |- **Solving Common Pain-Points:** Focus on why certain rules or steps are structured this way rather than memorizing templates.
                |
                |*Tip: Make sure to review this outline, self-test with the quizzes, and add a custom study note to your dashboard!*
            """.trimMargin()
        }

        val prompt = """
            You are Study Master AI Doubt Solver.
            Your task is to explain the academic concepts covered in the following video lecture to a student.
            
            Video Title: "$videoTitle"
            Concept Summary: "$conceptSummary"
            
            Provide a deep, engaging, clear, and comprehensive explanation of the topic. Wrap major sections with clear Markdown headings (e.g. ##, ###), use formatted bullet lists, bold text for key terminology, and provide practical real-world examples or practice workflows. Explain any difficult formulas, steps, or vocabulary. Keep it structured so it is extremely easy for a student to understand and learn the core subject perfectly.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = "You are Study Master AI Doubt Solver. You explain complex educational video topics clearly, using neat formatting and structures.")))
        )

        try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "The AI Doubt Solver was unable to process this video topic right now. Please try again."
        } catch (e: Exception) {
            e.printStackTrace()
            "AI doubt solving connection error. Deep conceptual details fallback:\n\nTopic: $videoTitle\nOutline: $conceptSummary\n\nPlease check your internet connection or secure API keys."
        }
    }

    /**
     * AI Doubt Solver - Generates standard structured study notes based on the video context.
     */
    suspend fun generateNotesForVideo(videoTitle: String, conceptSummary: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            return@withContext """
                |📝 **OFFICIAL STUDY NOTES: $videoTitle**
                |Created: ${java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.US).format(java.util.Date())}
                |
                |### INTRODUCTORY FRAMEWORK
                |This textbook note accompanies the lesson **"$videoTitle"**. It is prepared to clarify the following syllabus concepts:
                |- ${if (conceptSummary.isEmpty()) "General curriculum standards" else conceptSummary}
                |
                |### CORE CONCEPT ROADMAP
                |1. **First-Principles Synthesis:** Break the topic down into irreducible concepts (the foundation).
                |2. **Spaced Retrieval Patterns:** Active questioning is 10x more effective than passive reading. 
                |3. **Translation of Terms:** Use simple vocabulary to articulate complex details, which uncovers blind spots.
                |
                |### PRACTICE DRILL EXERCISE
                |Draft a 2-paragraph summary in your own words on how this video connects to your daily homework assignment. Check the AI quizzes to reinforce memory!
            """.trimMargin()
        }

        val prompt = """
            You are Study Master AI Doubt Solver.
            Your task is to create high-quality, professional, and structured academic study notes based on the following educational video.
            
            Video Title: "$videoTitle"
            Concept Summary: "$conceptSummary"
            
            Generate beautiful, complete, and formatted bulleted study notes of high educational value.
            Organize with clear headings (e.g. Introduction, Core Principles, Key Formulas/Steps, and Practice/Summary questions). Highlight critical formulas, definitions, and concepts in bold. Ensure the format is clean Markdown, suitable for copy-pasting or printing as an official study reference sheet.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = "You are Study Master AI Note Generator. You write pristine, structured, and easy-to-read academic study notes.")))
        )

        try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "The AI Note Generator is currently offline. Please try again."
        } catch (e: Exception) {
            e.printStackTrace()
            "Error generating structured notes. Simple core summary:\n\n* Topic: $videoTitle\n* Details: $conceptSummary\n\nPlease verify your API key configs."
        }
    }

    private fun getFallbackStudyAndQuiz(topic: String): AiStudyQuizResponse {
        return AiStudyQuizResponse(
            studyMaterial = """
                ### Comprehensive Study Notes: $topic
                
                The topic **$topic** is an essential subject area in modern academics. This educational guide breaks down the core concepts, first principles, and practical application rules of **$topic** to ensure high-mark retention.
                
                ### Core Pillars & Frameworks
                
                1.  **Fundamental Constants & Rules**: Understanding how the basic mechanics operate. Every major principle of **$topic** stems from simple, repeatable mechanics.
                2.  **Structural Interconnection**: Real-world relevance, formula relationships, or critical texts associated with **$topic**.
                3.  **Advanced Research Findings**: Modern innovations, common myths, or frequently misunderstood edge-cases.
                
                ### Tips for Exam Mastery
                
                *   **Concept Mapping**: Visualize how details branch out from core terms.
                *   **Immediate Practice**: Attempt practice exercises within 15 minutes of reviewing this summary.
                *   **Spaced Recalls**: Retest your memory of today's definitions in 24 hours, 3 days, and 1 week.
            """.trimIndent(),
            questions = listOf(
                AiMcqJson(
                    questionText = "Which first-principle approach is most crucial when tackling a difficult problem in $topic?",
                    options = listOf(
                        "Deconstructing the system into its core components first",
                        "Memorizing similar answer keys and guessing on the pattern",
                        "Skipping the theoretical parts and heading to advanced levels",
                        "Searching for shortcuts without learning the underlying mechanics"
                    ),
                    correctAnswer = "Deconstructing the system into its core components first",
                    explanation = "Deep master comprehension is built upon breaking down any complex topic into simple components that you are absolutely certain are true."
                ),
                AiMcqJson(
                    questionText = "What cognitive pattern is recommended to flatten the forgetting curve for $topic?",
                    options = listOf(
                        "Spaced recollection tests over regular time intervals",
                        "Re-reading identical study materials passively 10 times",
                        "Completing a marathon study block with zero breaks",
                        "Focusing only on the topics you already fully understand"
                    ),
                    correctAnswer = "Spaced recollection tests over regular time intervals",
                    explanation = "Spaced repetition leverages the spacing effect, strengthening neural connections over time and preserving learned patterns."
                ),
                AiMcqJson(
                    questionText = "Why are concept maps highly recommended for educational material like $topic?",
                    options = listOf(
                        "They visualize deep relationships and hierarchical linkages",
                        "They replace the need to do active retrieval testing",
                        "They guarantee a perfect score without studying notes",
                        "They are faster to make than standard flashcards"
                    ),
                    correctAnswer = "They visualize deep relationships and hierarchical linkages",
                    explanation = "Concept mapping forces active synthesis, enabling students to organize knowledge schemas logically."
                ),
                AiMcqJson(
                    questionText = "Under active study guidelines, when is the best time to attempt practice problems?",
                    options = listOf(
                        "Immediately or shortly after reviewing the theoretical concepts",
                        "Wait at least two weeks so your brain gets time to forget",
                        "Only during the final master mock examination",
                        "Never, since theory is sufficient for curriculum mastery"
                    ),
                    correctAnswer = "Immediately or shortly after reviewing the theoretical concepts",
                    explanation = "Practicing shortly after learning theory bridges the gap between active recall and muscle application, setting deep connections."
                ),
                AiMcqJson(
                    questionText = "Which metric acts as the ultimate indicator of true conceptual synthesis of $topic?",
                    options = listOf(
                        "Explaining the concept simply and robustly to a peer",
                        "Listing standard definitions verbatim from memory",
                        "Completing reading checklists without self-testing",
                        "Accumulating study timers without active progress logs"
                    ),
                    correctAnswer = "Explaining the concept simply and robustly to a peer",
                    explanation = "Re-explaining a complex topic requires you to translate technical terminology into everyday words, exposing any hidden gaps in understanding."
                )
            )
        )
    }
}
