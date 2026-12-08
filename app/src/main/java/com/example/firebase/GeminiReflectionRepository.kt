package com.example.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiReflectionRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface ReflectionPromptUiState {
    data object Idle : ReflectionPromptUiState
    data object Loading : ReflectionPromptUiState
    data class Streaming(val text: String) : ReflectionPromptUiState
    data class Success(val text: String) : ReflectionPromptUiState
    data class Error(val message: String) : ReflectionPromptUiState
}

class GeminiReflectionRepository {

    private val sharedSystemInstruction = content {
        text(
            "You are a gentle, grounded mindfulness and creative self-inquiry guide inside the Inner Atlas app. " +
                "Generate one concise, warm, open-ended personal reflection prompt (2-3 sentences max) tailored to the user's current theme. " +
                "Treat symbolic frameworks (astrology, chakras, human design, lunar phases, sacred geometry) purely as creative metaphors for reflection—" +
                "never make medical, diagnostic, psychological treatment, or predictive fortune-telling claims."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedSystemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = 512
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH thinking and rejects MINIMAL with HTTP 400; LOW keeps latency responsive.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    fun streamReflectionPrompt(contextDescription: String): Flow<ReflectionPromptUiState> = flow {
        emit(ReflectionPromptUiState.Loading)
        val promptText = buildString {
            append("Create one personal reflection prompt for this context:\n")
            append(contextDescription)
            append("\nKeep it concise (2-3 sentences), supportive, and directly relevant to what the user is exploring right now.")
        }

        try {
            val finalText = try {
                withTimeout(PRIMARY_TIMEOUT_MS) {
                    collectStreamFromModel(primaryModel, promptText) { partial ->
                        emit(ReflectionPromptUiState.Streaming(partial))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary Gemini model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    collectStreamFromModel(fallbackModel, promptText) { partial ->
                        emit(ReflectionPromptUiState.Streaming(partial))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientAiFailure(e)) {
                    throw e
                }
                Log.w(TAG, "Primary Gemini model hit transient failure; falling back", e)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    collectStreamFromModel(fallbackModel, promptText) { partial ->
                        emit(ReflectionPromptUiState.Streaming(partial))
                    }
                }
            }

            if (finalText.isNotBlank()) {
                emit(ReflectionPromptUiState.Success(finalText.trim()))
            } else {
                emit(ReflectionPromptUiState.Error("Gemini returned an empty reflection prompt. Please try again."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini reflection generation timed out after fallback", e)
            emit(ReflectionPromptUiState.Error("Reflection prompt request timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini reflection generation failed", e)
            emit(ReflectionPromptUiState.Error(e.localizedMessage ?: "Unable to generate reflection prompt."))
        }
    }

    private suspend fun collectStreamFromModel(
        model: GenerativeModel,
        prompt: String,
        onPartial: suspend (String) -> Unit
    ): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onPartial(buffer.toString())
            }
        }
        return buffer.toString()
    }
}
