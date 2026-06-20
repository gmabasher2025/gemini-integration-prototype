package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "responseMimeType") val responseMimeType: String? = "application/json",
    @Json(name = "temperature") val temperature: Float? = 0.8f
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = GenerationConfig(),
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class PartResponse(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class ContentResponse(
    @Json(name = "parts") val parts: List<PartResponse>
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: ContentResponse
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

// Data class representing the parsed Olympiad Math Problem
@JsonClass(generateAdapter = true)
data class OlympiadProblem(
    @Json(name = "question") val question: String,
    @Json(name = "options") val options: List<String>,
    @Json(name = "correct_answer") val correctAnswer: String,
    @Json(name = "visual_explanation") val visualExplanation: String
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun generateOlympiadProblem(difficulty: Int): OlympiadProblem? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // fallback if mock/not defined
            return getFallbackProblem(difficulty)
        }

        val prompt = "Create one unique creative mathematics problem for a child aged 9 to 10. " +
                "Theme should be fun (explorers, stars, candies, magic planets). " +
                "Incorporate logical reasoning, combinatorial math (Pigeonhole principle), or speed arithmetic patterns suitable for this age group. " +
                "Format of output MUST be a strict JSON object with fields: 'question' (rich text), 'options' (array of exactly 4 choices), 'correct_answer' (one of the elements in the choices), and 'visual_explanation' (playful explanations with visual text illustrations/emoji math, breaking down the pigeonhole/logic step-by-step cleanly so a kid can understand)."

        val systemPrompt = "You are a friendly, magical math sorcerer who designs fun, competitive but solvable math olimpiada puzzles for 9-10 year old kids in school, making educational stories. You always respond in raw valid JSON."

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        return try {
            val response = service.generateContent(apiKey, request)
            val jsonText = response.candidates?.getOrNull(0)?.content?.parts?.getOrNull(0)?.text
            if (jsonText != null) {
                // Parse JSON using Moshi
                val adapter = moshi.adapter(OlympiadProblem::class.java)
                adapter.fromJson(jsonText)
            } else {
                getFallbackProblem(difficulty)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            getFallbackProblem(difficulty)
        }
    }

    private fun getFallbackProblem(difficulty: Int): OlympiadProblem {
        val problems = listOf(
            OlympiadProblem(
                question = "In a colorful candy bowl, there are 4 mystery flavors: Cherry Red, Moon Blue, Lemon Sun, and Grape Glow. If you close your eyes, what is the least number of candies you must pick to make SURE you have at least 2 of the exact same flavor?",
                options = listOf("3", "4", "5", "8"),
                correctAnswer = "5",
                visualExplanation = "Let's use the Magic Pigeonhole Principle! 🌟\n• Imagine the 4 flavors are 4 colorful boxes.\n• If you pick 4 candies, you might get 1 Red, 1 Blue, 1 Sun, and 1 Grape. Everyone is lonely! (No doubles!)\n• But when you pick the 5th candy 🍬, it MUST go into one of those 4 boxes, because we only have 4 flavor of candies!\n• 🌟 Box Example:\n  [🍬] [🍬] [🍬] [🍬] + 🍬th candy!\n• Now, one colored box has at least TWO candies of the same flavor! So the magic number is 5!"
            ),
            OlympiadProblem(
                question = "Professor Starry has 3 magic keys and 3 locked treasure chests. Each key fits exactly one chest. In the worst case, how many times must the professor test keys in locks to find which key opens which chest?",
                options = listOf("2", "3", "4", "6"),
                correctAnswer = "3",
                visualExplanation = "Let's draw this out chest-by-chest! 🗝️✨\n• Chest 1: We try Key A (fail). We try Key B (fail). Now we know Chest 1 must fit Key C! (2 tries)\n• Chest 2: We have Key A and Key B left. We try Key A in Chest 2. If it fits, we are done! If it doesn't fit, it must be Key B! (1 try)\n• Chest 3: We have 1 key left, and we are 100% sure it opens Chest 3! (0 tries)\n• Summing them up:\n  2 + 1 + 0 = 3 tries in the worst possible luck!"
            ),
            OlympiadProblem(
                question = "A magical lotus flower doubles its size on a pond every single day. If it takes exactly 10 days for the lotus to completely cover the entire pond, on which day was the pond exactly HALF-covered?",
                options = listOf("5th Day", "7th Day", "9th Day", "8th Day"),
                correctAnswer = "9th Day",
                visualExplanation = "Let's walk backwards through time! 🕰️🌺\n• On Day 10, the pond is FULL (100% covered).\n• Since the lotus doubles in size every day, going backward means it was half the size the day before!\n• Half of Full (100%) is Half (50%).\n• Therefore, on Day 9, it was exactly half covered!\n• Day 9: 🌓 Half covered\n• Day 10: 🌕 Fully covered (doubled!)"
            )
        )
        return problems.random()
    }
}
