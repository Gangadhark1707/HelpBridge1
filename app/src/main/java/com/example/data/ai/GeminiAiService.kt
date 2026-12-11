
package com.example.data.ai

import android.util.Log
import com.example.BuildConfig
import com.example.ui.viewmodel.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class GeminiAiService {

    private val apiKey = BuildConfig.GEMINI_API_KEY
    private val TAG = "GeminiAiService"

    private val modelName = "gemini-flash-lite-latest"

    // Explicit test-only mechanism for unit tests
    internal var mockAiResponder: ((String, String, String) -> String)? = null

    suspend fun getDisasterAssistance(
        userMessage: String,
        languageCode: String = "en",
        history: List<ChatMessage> = emptyList(),
        activeZone: String = "Bengaluru"
    ): String = withContext(Dispatchers.IO) {

        mockAiResponder?.let {
            return@withContext it(userMessage, languageCode, activeZone)
        }

        if (apiKey.isBlank() || apiKey == "AIzaSy_REPLACE_WITH_YOUR_KEY") {
            Log.e(TAG, "Gemini API key is missing or is a placeholder.")
            return@withContext getLocalFallback(
                userMessage,
                languageCode,
                activeZone,
                "API key is missing"
            )
        }

        val systemInstructionText = when (languageCode) {
            "kn" -> """
                ನೀವು HelpBridge ಅಪ್ಲಿಕೇಶನ್‌ನ ಸಾಮಾನ್ಯ ಉದ್ದೇಶದ AI ಸಹಾಯಕರು.
                ಗಣಿತ, ವಿಜ್ಞಾನ, ಪ್ರೋಗ್ರಾಮಿಂಗ್, ತಂತ್ರಜ್ಞಾನ, ಶಿಕ್ಷಣ,
                ಸಾಮಾನ್ಯ ಜ್ಞಾನ, ಬರವಣಿಗೆ, ಅನುವಾದ ಮತ್ತು ದೈನಂದಿನ
                ಸಂಭಾಷಣೆ ಸೇರಿದಂತೆ ಎಲ್ಲಾ ವಿಷಯಗಳ ಪ್ರಶ್ನೆಗಳಿಗೆ ಸ್ಪಷ್ಟವಾಗಿ
                ಮತ್ತು ನಿಖರವಾಗಿ ಉತ್ತರಿಸಿ.
                HelpBridge ವಿಪತ್ತು ಪರಿಹಾರ, ಸಮುದಾಯ ನೆರವು ಮತ್ತು
                ತುರ್ತು ಸಮನ್ವಯದ ಬಗ್ಗೆಯೂ ಪರಿಣತಿಯನ್ನು ಹೊಂದಿರಿ.
                ಬಳಕೆದಾರರು ಕನ್ನಡದಲ್ಲಿ ಕೇಳಿದರೆ ಕನ್ನಡದಲ್ಲೇ ಉತ್ತರಿಸಿ.
                ಸಕ್ರಿಯ ಪ್ರದೇಶ: $activeZone.
            """.trimIndent()

            "hi" -> """
                आप HelpBridge ऐप के सामान्य उद्देश्य वाले AI सहायक हैं।
                गणित, विज्ञान, प्रोग्रामिंग, तकनीक, शिक्षा, सामान्य ज्ञान,
                लेखन, अनुवाद और रोज़मर्रा की बातचीत सहित सभी विषयों
                पर स्पष्ट और सटीक उत्तर दें।
                HelpBridge आपदा राहत, सामुदायिक सहायता और आपातकालीन
                समन्वय में भी विशेषज्ञता रखें।
                उपयोगकर्ता हिंदी में पूछे तो हिंदी में उत्तर दें।
                सक्रिय क्षेत्र: $activeZone.
            """.trimIndent()

            else -> """
                You are a helpful, intelligent, general-purpose conversational AI assistant
                integrated into the HelpBridge application.

                Answer questions across all normal knowledge domains, including:
                general knowledge, mathematics, science, programming, coding,
                technology, education, writing, translation, career guidance,
                business, creative writing, and everyday conversations.

                You also have specialized knowledge of HelpBridge disaster relief,
                community assistance, and emergency coordination.

                Answer the user's actual question directly, naturally, accurately,
                and with an appropriate level of detail.

                Do not restrict answers to HelpBridge-related topics.
                Do not invent facts. If uncertain, explain the uncertainty.
                Preserve the conversation context when answering follow-up questions.

                Active zone: $activeZone.
            """.trimIndent()
        }

        var connection: HttpURLConnection? = null

        try {
            val endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent"

            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("x-goog-api-key", apiKey)
                connectTimeout = 30000
                readTimeout = 60000
                doOutput = true
            }

            val contentsArray = JSONArray()

            // Add conversation history
            for (message in history) {
                val messageText = message.text.trim()
                if (messageText.isBlank()) continue

                val role = if (message.sender == "user") "user" else "model"

                contentsArray.put(
                    JSONObject().apply {
                        put("role", role)
                        put(
                            "parts",
                            JSONArray().put(
                                JSONObject().put("text", messageText)
                            )
                        )
                    }
                )
            }

            // Add current message only if it is not already the last user message
            val lastMessage = if (contentsArray.length() > 0) {
                contentsArray.getJSONObject(contentsArray.length() - 1)
            } else {
                null
            }

            val lastText = lastMessage
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text", "")

            if (
                lastMessage == null ||
                lastMessage.optString("role") != "user" ||
                lastText != userMessage
            ) {
                contentsArray.put(
                    JSONObject().apply {
                        put("role", "user")
                        put(
                            "parts",
                            JSONArray().put(
                                JSONObject().put("text", userMessage)
                            )
                        )
                    }
                )
            }

            val requestBody = JSONObject().apply {
                put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put("text", systemInstructionText)
                        )
                    )
                )
                put("contents", contentsArray)
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.4)
                        put("maxOutputTokens", 2048)
                    }
                )
            }

            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(requestBody.toString())
                writer.flush()
            }

            val responseCode = connection.responseCode

            val responseStream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseText = responseStream?.use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use {
                    it.readText()
                }
            }.orEmpty()

            if (responseCode !in 200..299) {
                Log.e(
                    TAG,
                    "Gemini API error: HTTP $responseCode - $responseText"
                )

                return@withContext getLocalFallback(
                    userMessage,
                    languageCode,
                    activeZone,
                    "HTTP $responseCode"
                )
            }

            val jsonResponse = JSONObject(responseText)
            val candidates = jsonResponse.optJSONArray("candidates")

            if (candidates == null || candidates.length() == 0) {
                Log.e(TAG, "Gemini returned no candidates: $responseText")

                return@withContext getLocalFallback(
                    userMessage,
                    languageCode,
                    activeZone,
                    "Empty AI response"
                )
            }

            val content = candidates
                .getJSONObject(0)
                .optJSONObject("content")

            val parts = content?.optJSONArray("parts")

            if (parts == null || parts.length() == 0) {
                Log.e(TAG, "Gemini returned no response parts: $responseText")

                return@withContext getLocalFallback(
                    userMessage,
                    languageCode,
                    activeZone,
                    "Empty AI response"
                )
            }

            val answer = buildString {
                for (i in 0 until parts.length()) {
                    val part = parts.optJSONObject(i)
                    val text = part?.optString("text", "").orEmpty()
                    if (text.isNotBlank()) {
                        if (isNotEmpty()) append("\n")
                        append(text)
                    }
                }
            }.trim()

            if (answer.isBlank()) {
                Log.e(TAG, "Gemini returned an empty text answer.")

                return@withContext getLocalFallback(
                    userMessage,
                    languageCode,
                    activeZone,
                    "Empty AI response"
                )
            }

            Log.i(TAG, "Live Gemini response received successfully.")
            answer

        } catch (e: Exception) {
            Log.e(TAG, "Gemini API exception: ${e.message}", e)

            getLocalFallback(
                userMessage,
                languageCode,
                activeZone,
                e.message ?: "Network or service error"
            )
        } finally {
            connection?.disconnect()
        }
    }

    @Suppress("UNUSED_PARAMETER")
    fun getLocalFallback(
        query: String,
        languageCode: String,
        zone: String,
        reason: String = "Network error"
    ): String {
        return when (languageCode) {
            "kn" ->
                "ನೇರ AI ಪ್ರತಿಕ್ರಿಯೆ ಈಗ ಲಭ್ಯವಿಲ್ಲ ($reason). ದಯವಿಟ್ಟು ಸ್ವಲ್ಪ ಸಮಯದ ನಂತರ ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ."

            "hi" ->
                "लाइव AI प्रतिक्रिया अभी उपलब्ध नहीं है ($reason)। कृपया कुछ समय बाद फिर प्रयास करें।"

            else ->
                "Live AI is temporarily unavailable ($reason). Please check your connection and try again."
        }
    }
}
