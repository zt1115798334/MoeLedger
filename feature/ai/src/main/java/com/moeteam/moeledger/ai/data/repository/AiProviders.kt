package com.moeteam.moeledger.ai.data.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.ai.data.remote.api.*
import com.moeteam.moeledger.ai.data.remote.dto.*
import com.moeteam.moeledger.ai.domain.model.AiConfig
import com.moeteam.moeledger.ai.domain.model.AiProvider
import com.moeteam.moeledger.ai.domain.model.AiResponse
import com.moeteam.moeledger.ai.domain.repository.ChatMessage
import javax.inject.Inject
import javax.inject.Named

// ==========================================
// OpenAI Provider
// ==========================================

class OpenAiProvider @Inject constructor(
    private val api: OpenAiApi
) : com.moeteam.moeledger.ai.domain.repository.AiProvider {
    
    override suspend fun chat(
        messages: List<ChatMessage>,
        config: AiConfig?
    ): MoeResult<AiResponse> {
        return try {
            val request = ChatCompletionRequest(
                model = config?.model ?: "gpt-4",
                messages = messages.map { ChatMessage(it.role, it.content) },
                temperature = config?.temperature ?: 0.7f,
                max_tokens = config?.maxTokens ?: 2000
            )
            
            val response = api.chatCompletion(
                apiKey = "Bearer ${config?.apiKey ?: ""}",
                request = request
            )
            
            if (response.isSuccessful) {
                val body = response.body() ?: return MoeResult.Error("响应为空")
                val choice = body.choices?.firstOrNull()
                val content = choice?.message?.content ?: return MoeResult.Error("内容为空")
                
                MoeResult.Success(AiResponse(
                    content = content,
                    model = body.model,
                    tokensUsed = body.usage?.total_tokens,
                    finishReason = choice.finish_reason
                ))
            } else {
                MoeResult.Error("API请求失败: ${response.message()}")
            }
        } catch (e: Exception) {
            MoeResult.Error("OpenAI请求失败: ${e.message}")
        }
    }
    
    override suspend fun isAvailable(): Boolean {
        return try {
            val response = api.chatCompletion(
                apiKey = "Bearer test",
                request = ChatCompletionRequest(
                    model = "gpt-4",
                    messages = listOf(ChatMessage("user", "test")),
                    max_tokens = 1
                )
            )
            response.isSuccessful || response.code() == 401 // 401表示API可用但Key无效
        } catch (e: Exception) {
            false
        }
    }
}

// ==========================================
// DeepSeek Provider
// ==========================================

class DeepSeekProvider @Inject constructor(
    private val api: DeepSeekApi
) : com.moeteam.moeledger.ai.domain.repository.AiProvider {
    
    override suspend fun chat(
        messages: List<ChatMessage>,
        config: AiConfig?
    ): MoeResult<AiResponse> {
        return try {
            val request = ChatCompletionRequest(
                model = config?.model ?: "deepseek-chat",
                messages = messages.map { ChatMessage(it.role, it.content) },
                temperature = config?.temperature ?: 0.7f,
                max_tokens = config?.maxTokens ?: 2000
            )
            
            val response = api.chatCompletion(
                apiKey = "Bearer ${config?.apiKey ?: ""}",
                request = request
            )
            
            if (response.isSuccessful) {
                val body = response.body() ?: return MoeResult.Error("响应为空")
                val choice = body.choices?.firstOrNull()
                val content = choice?.message?.content ?: return MoeResult.Error("内容为空")
                
                MoeResult.Success(AiResponse(
                    content = content,
                    model = body.model,
                    tokensUsed = body.usage?.total_tokens,
                    finishReason = choice.finish_reason
                ))
            } else {
                MoeResult.Error("API请求失败: ${response.message()}")
            }
        } catch (e: Exception) {
            MoeResult.Error("DeepSeek请求失败: ${e.message}")
        }
    }
    
    override suspend fun isAvailable(): Boolean {
        return try {
            val response = api.chatCompletion(
                apiKey = "Bearer test",
                request = ChatCompletionRequest(
                    model = "deepseek-chat",
                    messages = listOf(ChatMessage("user", "test")),
                    max_tokens = 1
                )
            )
            response.isSuccessful || response.code() == 401
        } catch (e: Exception) {
            false
        }
    }
}

// ==========================================
// Claude Provider
// ==========================================

class ClaudeProvider @Inject constructor(
    private val api: ClaudeApi
) : com.moeteam.moeledger.ai.domain.repository.AiProvider {
    
    override suspend fun chat(
        messages: List<ChatMessage>,
        config: AiConfig?
    ): MoeResult<AiResponse> {
        return try {
            val systemMessage = messages.find { it.role == "system" }?.content
            val userMessages = messages.filter { it.role != "system" }
            
            val request = ClaudeMessageRequest(
                model = config?.model ?: "claude-3-opus-20240229",
                messages = userMessages.map { ClaudeMessage(it.role, it.content) },
                system = systemMessage,
                max_tokens = config?.maxTokens ?: 2000,
                temperature = config?.temperature ?: 0.7f
            )
            
            val response = api.createMessage(
                apiKey = config?.apiKey ?: "",
                request = request
            )
            
            if (response.isSuccessful) {
                val body = response.body() ?: return MoeResult.Error("响应为空")
                val content = body.content?.firstOrNull()?.text ?: return MoeResult.Error("内容为空")
                
                MoeResult.Success(AiResponse(
                    content = content,
                    model = body.model,
                    tokensUsed = body.usage?.let { it.input_tokens?.plus(it.output_tokens ?: 0) },
                    finishReason = body.stop_reason
                ))
            } else {
                MoeResult.Error("API请求失败: ${response.message()}")
            }
        } catch (e: Exception) {
            MoeResult.Error("Claude请求失败: ${e.message}")
        }
    }
    
    override suspend fun isAvailable(): Boolean {
        return try {
            val response = api.createMessage(
                apiKey = "test",
                request = ClaudeMessageRequest(
                    model = "claude-3-opus-20240229",
                    messages = listOf(ClaudeMessage("user", "test")),
                    max_tokens = 1
                )
            )
            response.isSuccessful || response.code() == 401
        } catch (e: Exception) {
            false
        }
    }
}

// ==========================================
// Gemini Provider
// ==========================================

class GeminiProvider @Inject constructor(
    private val api: GeminiApi
) : com.moeteam.moeledger.ai.domain.repository.AiProvider {
    
    override suspend fun chat(
        messages: List<ChatMessage>,
        config: AiConfig?
    ): MoeResult<AiResponse> {
        return try {
            val contents = messages.map { message ->
                GeminiContent(
                    parts = listOf(GeminiPart(message.content)),
                    role = if (message.role == "assistant") "model" else "user"
                )
            }
            
            val request = GeminiGenerateRequest(
                contents = contents,
                generationConfig = GeminiGenerationConfig(
                    temperature = config?.temperature ?: 0.7f,
                    maxOutputTokens = config?.maxTokens ?: 2000
                )
            )
            
            val response = api.generateContent(
                model = config?.model ?: "gemini-pro",
                apiKey = config?.apiKey ?: "",
                request = request
            )
            
            if (response.isSuccessful) {
                val body = response.body() ?: return MoeResult.Error("响应为空")
                val candidate = body.candidates?.firstOrNull()
                val content = candidate?.content?.parts?.firstOrNull()?.text 
                    ?: return MoeResult.Error("内容为空")
                
                MoeResult.Success(AiResponse(
                    content = content,
                    model = config?.model ?: "gemini-pro",
                    finishReason = candidate.finishReason
                ))
            } else {
                MoeResult.Error("API请求失败: ${response.message()}")
            }
        } catch (e: Exception) {
            MoeResult.Error("Gemini请求失败: ${e.message}")
        }
    }
    
    override suspend fun isAvailable(): Boolean {
        return try {
            val response = api.generateContent(
                model = "gemini-pro",
                apiKey = "test",
                request = GeminiGenerateRequest(
                    contents = listOf(GeminiContent(parts = listOf(GeminiPart("test"))))
                )
            )
            response.isSuccessful || response.code() == 401
        } catch (e: Exception) {
            false
        }
    }
}

// ==========================================
// Provider Factory
// ==========================================

object AiProviderFactory {
    
    fun createProvider(
        type: AiProvider,
        openAiApi: OpenAiApi? = null,
        deepSeekApi: DeepSeekApi? = null,
        claudeApi: ClaudeApi? = null,
        geminiApi: GeminiApi? = null
    ): com.moeteam.moeledger.ai.domain.repository.AiProvider {
        return when (type) {
            AiProvider.OPENAI -> OpenAiProvider(openAiApi ?: throw IllegalStateException("OpenAiApi not provided"))
            AiProvider.DEEPSEEK -> DeepSeekProvider(deepSeekApi ?: throw IllegalStateException("DeepSeekApi not provided"))
            AiProvider.CLAUDE -> ClaudeProvider(claudeApi ?: throw IllegalStateException("ClaudeApi not provided"))
            AiProvider.GEMINI -> GeminiProvider(geminiApi ?: throw IllegalStateException("GeminiApi not provided"))
        }
    }
}
