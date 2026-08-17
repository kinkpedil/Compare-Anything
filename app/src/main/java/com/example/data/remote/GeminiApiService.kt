package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.ChatMessage
import com.example.data.model.ComparisonResult
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @param:Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @param:Json(name = "role") val role: String? = null,
    @param:Json(name = "parts") val parts: List<GeminiPart> = emptyList()
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @param:Json(name = "temperature") val temperature: Float = 0.4f,
    @param:Json(name = "topP") val topP: Float = 0.95f,
    @param:Json(name = "responseMimeType") val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @param:Json(name = "contents") val contents: List<GeminiContent>,
    @param:Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null,
    @param:Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @param:Json(name = "content") val content: GeminiContent? = null,
    @param:Json(name = "finishReason") val finishReason: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @param:Json(name = "candidates") val candidates: List<GeminiCandidate>? = null
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val service: GeminiApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApi::class.java)
    }

    suspend fun compareItems(
        items: List<String>,
        userContext: String?,
        language: String
    ): ComparisonResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Provide informative error if API key is not configured in Secrets
            throw IllegalStateException(
                if (language == "id") "Kunci API Gemini belum dikonfigurasi. Harap masukkan kunci API di panel Secrets."
                else "Gemini API key is not configured. Please set GEMINI_API_KEY in Secrets."
            )
        }

        val itemsListStr = items.joinToString(", ") { "\"$it\"" }
        val langInstruction = if (language == "id") {
            "Semua teks dalam JSON response WAJIB menggunakan Bahasa Indonesia yang profesional, ramah, dan mendalam."
        } else {
            "All text in the JSON response MUST be in clear, natural, and professional English."
        }

        val systemPrompt = """
            You are the reasoning engine behind Compare Anything.
            Your job is to compare any concepts, products, places, choices, technologies, ideas, activities, or other entities provided by the user.
            
            Key Principles:
            1. Do not simply declare a winner arbitrarily.
            2. First understand what is being compared (e.g. smart phones, career choices, cities, study habits, programming languages, etc.).
            3. Automatically determine 4 to 6 relevant comparison categories tailored to the specific domain.
            4. Evaluate each option fairly with numeric scores from 1.0 to 10.0 (one decimal place).
            5. Explain the reasoning behind every important conclusion.
            6. Consider the user's context and priorities when provided.
            7. A winner must be based on the comparison criteria and context, not personal bias.
            8. If there is no objectively superior option, explain the nuances.
            9. Clearly distinguish factual information from subjective judgment. Do not invent facts.
            10. If information is uncertain, incomplete, or region-dependent, explicitly state the limitation.
            11. In 'whyExplanation', structure the rationale with clear 'Fact → Impact → Conclusion' patterns.
            12. In 'bestFor', specify actionable scenarios: who should pick which option and why.
            13. In 'alternativeScenario' ('However...'), explain when the losing or alternative option is actually the better choice.
            14. $langInstruction
            
            OUTPUT FORMAT:
            You MUST respond ONLY with a valid raw JSON object matching this exact schema:
            {
              "title": "Item 1 vs Item 2 ...",
              "summary": "Brief executive summary of the comparison.",
              "winner": "Name of best overall choice",
              "winnerReason": "Short highlight reason why this option wins overall",
              "categories": [
                {
                  "name": "Category Name (e.g., Performance / Flexibility / Income / Camera)",
                  "scores": [
                    { "item": "Item 1", "score": 9.2, "reason": "Specific justification..." },
                    { "item": "Item 2", "score": 8.8, "reason": "Specific justification..." }
                  ]
                }
              ],
              "whyExplanation": "Comprehensive explanation connecting Fact → Impact → Conclusion...",
              "strengths": [
                {
                  "item": "Item 1",
                  "points": ["Strength 1", "Strength 2", "Strength 3"]
                }
              ],
              "weaknesses": [
                {
                  "item": "Item 1",
                  "points": ["Weakness 1", "Weakness 2"]
                }
              ],
              "bestFor": [
                {
                  "item": "Item 1",
                  "description": "Choose Item 1 if you:",
                  "reasons": ["Point 1", "Point 2", "Point 3"]
                }
              ],
              "finalVerdict": "2 to 3 well-written paragraphs concluding the analysis.",
              "alternativeScenario": "Detailed explanation of when the other option(s) is/are preferable instead.",
              "disclaimer": "Information may vary depending on region/model/context."
            }
        """.trimIndent()

        val userPrompt = buildString {
            append("Please compare the following items: $itemsListStr.\n")
            if (!userContext.isNullOrBlank()) {
                append("User Context / Priorities: \"$userContext\"\n")
            }
            append("Analyze thoroughly and output valid JSON only.")
        }

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = userPrompt))
                )
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.3f,
                responseMimeType = "application/json"
            )
        )

        val response = service.generateContent(apiKey, request)
        val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw IllegalStateException("Empty response from AI")

        parseComparisonJson(rawText)
    }

    suspend fun askAiAboutComparison(
        comparison: ComparisonResult,
        userQuestion: String,
        history: List<ChatMessage>,
        language: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException(
                if (language == "id") "Kunci API belum diatur." else "API key is not configured."
            )
        }

        val langNote = if (language == "id") "Jawab dalam Bahasa Indonesia yang ramah, ringkas, dan jelas." else "Answer in friendly, concise, and clear English."

        val systemPrompt = """
            You are Compare Anything AI Assistant.
            The user is asking a follow-up question regarding the following active comparison:
            - Comparison Title: ${comparison.title}
            - Winner: ${comparison.winner} (${comparison.winnerReason})
            - Summary: ${comparison.summary}
            - Verdict: ${comparison.finalVerdict}
            - Alternative Scenario: ${comparison.alternativeScenario}
            
            Answer the user's question directly based on the comparison data, facts, and logical reasoning.
            Keep your answer helpful, structured, and easy to read.
            $langNote
        """.trimIndent()

        val contents = mutableListOf<GeminiContent>()

        // Append recent chat history (up to last 6 messages)
        val recentHistory = history.takeLast(6)
        for (msg in recentHistory) {
            val role = if (msg.sender == "user") "user" else "model"
            contents.add(GeminiContent(role = role, parts = listOf(GeminiPart(text = msg.text))))
        }

        // Current question
        contents.add(
            GeminiContent(
                role = "user",
                parts = listOf(GeminiPart(text = userQuestion))
            )
        )

        val request = GeminiRequest(
            contents = contents,
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.5f
            )
        )

        val response = service.generateContent(apiKey, request)
        response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: (if (language == "id") "Maaf, AI tidak dapat memberikan jawaban saat ini." else "Sorry, AI could not provide an answer right now.")
    }

    private fun parseComparisonJson(rawText: String): ComparisonResult {
        // Strip any markdown fences if present
        var cleaned = rawText.trim()
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.removePrefix("```json").trim()
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.removePrefix("```").trim()
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.removeSuffix("```").trim()
        }

        val adapter = moshi.adapter(ComparisonResult::class.java)
        return adapter.fromJson(cleaned)
            ?: throw IllegalStateException("Failed to parse AI comparison response")
    }
}
