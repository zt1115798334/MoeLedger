package com.moeteam.moeledger.ai.data.remote.dto

import kotlinx.serialization.Serializable

// ==========================================
// OpenAI / DeepSeek DTOs
// ==========================================

@Serializable
data class ChatCompletionRequest(
    val model: String = "gpt-4",
    val messages: List<ChatMessage>,
    val temperature: Float = 0.7f,
    val max_tokens: Int = 2000,
    val top_p: Float = 1f,
    val frequency_penalty: Float = 0f,
    val presence_penalty: Float = 0f
)

@Serializable
data class ChatMessage(
    val role: String, // "system", "user", "assistant"
    val content: String
)

@Serializable
data class ChatCompletionResponse(
    val id: String? = null,
    val `object`: String? = null,
    val created: Long? = null,
    val model: String? = null,
    val choices: List<Choice>? = null,
    val usage: Usage? = null
)

@Serializable
data class Choice(
    val index: Int? = null,
    val message: ChatMessage? = null,
    val finish_reason: String? = null
)

@Serializable
data class Usage(
    val prompt_tokens: Int? = null,
    val completion_tokens: Int? = null,
    val total_tokens: Int? = null
)

// ==========================================
// Claude DTOs
// ==========================================

@Serializable
data class ClaudeMessageRequest(
    val model: String = "claude-3-opus-20240229",
    val max_tokens: Int = 2000,
    val messages: List<ClaudeMessage>,
    val system: String? = null,
    val temperature: Float = 0.7f,
    val top_p: Float = 1f
)

@Serializable
data class ClaudeMessage(
    val role: String, // "user", "assistant"
    val content: String
)

@Serializable
data class ClaudeMessageResponse(
    val id: String? = null,
    val type: String? = null,
    val role: String? = null,
    val content: List<ClaudeContent>? = null,
    val model: String? = null,
    val stop_reason: String? = null,
    val usage: ClaudeUsage? = null
)

@Serializable
data class ClaudeContent(
    val type: String? = null,
    val text: String? = null
)

@Serializable
data class ClaudeUsage(
    val input_tokens: Int? = null,
    val output_tokens: Int? = null
)

// ==========================================
// Gemini DTOs
// ==========================================

@Serializable
data class GeminiGenerateRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null,
    val safetySettings: List<GeminiSafetySetting>? = null
)

@Serializable
data class GeminiContent(
    val parts: List<GeminiPart>,
    val role: String? = null
)

@Serializable
data class GeminiPart(
    val text: String
)

@Serializable
data class GeminiGenerationConfig(
    val temperature: Float = 0.7f,
    val topP: Float = 1f,
    val topK: Int = 40,
    val maxOutputTokens: Int = 2000
)

@Serializable
data class GeminiSafetySetting(
    val category: String,
    val threshold: String
)

@Serializable
data class GeminiGenerateResponse(
    val candidates: List<GeminiCandidate>? = null,
    val promptFeedback: GeminiPromptFeedback? = null
)

@Serializable
data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null,
    val index: Int? = null,
    val safetyRatings: List<GeminiSafetyRating>? = null
)

@Serializable
data class GeminiPromptFeedback(
    val safetyRatings: List<GeminiSafetyRating>? = null
)

@Serializable
data class GeminiSafetyRating(
    val category: String? = null,
    val probability: String? = null
)

// ==========================================
// 统一响应包装
// ==========================================

data class UnifiedAiResponse(
    val content: String,
    val model: String? = null,
    val tokensUsed: Int? = null,
    val finishReason: String? = null
)
