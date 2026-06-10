package com.example.network

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini REST API Models for Moshi ---
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null,
    val generationConfig: GeminiGenerationConfig? = null
)

data class GeminiContent(
    val role: String? = null,
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String
)

data class GeminiGenerationConfig(
    val temperature: Float = 0.7f,
    val topP: Float = 0.95f
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    val content: GeminiContent?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: GeminiApiService by lazy {
        retrofit.create(GeminiApiService::class.java)
    }

    /**
     * Checks if a valid API key is present in BuildConfig.
     */
    fun hasApiKey(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return !key.isNullOrEmpty() && key != "MY_GEMINI_API_KEY"
    }

    /**
     * Sends a chat prompt to Gemini block-by-block, maintaining conversational history context.
     */
    suspend fun chatWithGemini(
        prompt: String,
        history: List<Pair<String, Boolean>> = emptyList() // Pair of <text, isUser>
    ): String {
        if (!hasApiKey()) {
            return "Koneksi ke Gemini AI gagal: API Key Anda belum diatur atau masih menggunakan placeholder. Silakan masukkan GEMINI_API_KEY Anda di Secrets panel di AI Studio."
        }

        val formattedContents = mutableListOf<GeminiContent>()

        // Map chat context/history to Gemini's expected role structure
        for (turn in history) {
            val role = if (turn.second) "user" else "model"
            formattedContents.add(
                GeminiContent(
                    role = role,
                    parts = listOf(GeminiPart(text = turn.first))
                )
            )
        }

        // Add today's current user question
        formattedContents.add(
            GeminiContent(
                role = "user",
                parts = listOf(GeminiPart(text = prompt))
            )
        )

        val request = GeminiRequest(
            contents = formattedContents,
            systemInstruction = GeminiContent(
                parts = listOf(
                    GeminiPart(
                        text = "Anda adalah Gemini Meta-AI, asisten pintar bawaan dari aplikasi TalkFlow (asisten chatting modern). " +
                                "Tugas Anda adalah memberikan jawaban chatting yang ramah, informatif, singkat, natural, dan interaktif menggunakan Bahasa Indonesia yang santun tetapi santai seperti teman chatting. " +
                                "Gunakan emoji sesekali agar chat keliatan hidup."
                    )
                )
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.7f)
        )

        return try {
            val response = service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Maaf, saya tidak menerima respons apa pun dari model AI."
        } catch (e: Exception) {
            "Error: ${e.localizedMessage ?: "Kegagalan koneksi jaringan atau otorisasi API key."}"
        }
    }
}
