package com.moeteam.moeledger.ai.data.remote.api

import com.moeteam.moeledger.ai.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

// ==========================================
// OpenAI API
// ==========================================

interface OpenAiApi {
    
    @POST("v1/chat/completions")
    suspend fun chatCompletion(
        @Header("Authorization") apiKey: String,
        @Body request: ChatCompletionRequest
    ): Response<ChatCompletionResponse>
}

// ==========================================
// DeepSeek API (兼容 OpenAI)
// ==========================================

interface DeepSeekApi {
    
    @POST("v1/chat/completions")
    suspend fun chatCompletion(
        @Header("Authorization") apiKey: String,
        @Body request: ChatCompletionRequest
    ): Response<ChatCompletionResponse>
}

// ==========================================
// Claude API
// ==========================================

interface ClaudeApi {
    
    @POST("v1/messages")
    suspend fun createMessage(
        @Header("x-api-key") apiKey: String,
        @Header("anthropic-version") version: String = "2023-06-01",
        @Body request: ClaudeMessageRequest
    ): Response<ClaudeMessageResponse>
}

// ==========================================
// Gemini API
// ==========================================

interface GeminiApi {
    
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiGenerateRequest
    ): Response<GeminiGenerateResponse>
}
