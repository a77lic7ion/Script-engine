package com.example.data.repository

import com.example.BuildConfig
import com.example.data.local.ConfigDao
import com.example.data.local.ScriptHistoryDao
import com.example.data.model.AppConfig
import com.example.data.model.ScriptHistory
import com.example.data.network.ChatApiService
import com.example.data.network.GeminiContent
import com.example.data.network.GeminiPart
import com.example.data.network.GeminiRequest
import com.example.data.network.OpenAiChatRequest
import com.example.data.network.OpenAiMessage
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class ScriptRepository(
    private val configDao: ConfigDao,
    private val historyDao: ScriptHistoryDao,
    private val apiService: ChatApiService
) {

    val configFlow: Flow<AppConfig?> = configDao.getConfigFlow()
    val historyFlow: Flow<List<ScriptHistory>> = historyDao.getAllHistoryFlow()

    suspend fun getAppConfig(): AppConfig {
        return configDao.getConfigDirect() ?: AppConfig().also {
            configDao.saveConfig(it)
        }
    }

    suspend fun saveAppConfig(config: AppConfig) {
        configDao.saveConfig(config)
    }

    suspend fun insertHistory(script: ScriptHistory): Long {
        return historyDao.insertScript(script)
    }

    suspend fun deleteHistoryById(id: Int) {
        historyDao.deleteScriptById(id)
    }

    suspend fun clearHistory() {
        historyDao.clearAllHistory()
    }

    suspend fun expandScript(brief: String): String {
        val config = getAppConfig()
        return when (config.selectedProvider.uppercase()) {
            "GEMINI" -> expandWithGemini(brief, config)
            else -> expandWithOpenAiStyle(brief, config)
        }
    }

    private suspend fun expandWithGemini(brief: String, config: AppConfig): String {
        // Find Gemini Key: direct config key, fallback to BuildConfig
        val apiKey = config.geminiApiKey.trim().ifEmpty {
            BuildConfig.GEMINI_API_KEY.trim()
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException("Gemini API key is not configured. Please supply a valid key in settings or secrets.")
        }

        val model = config.geminiModel.trim().ifEmpty { "gemini-3.5-flash" }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = "Episode Brief / Outline:\n\n$brief")))
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = SYS_PROMPT)))
        )

        val response = apiService.getGeminiCompletion(url, request)
        val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
        if (text != null) {
            return text
        } else {
            throw IOException("Failed to obtain generation from Gemini. Check model selection or billing status.")
        }
    }

    private suspend fun expandWithOpenAiStyle(brief: String, config: AppConfig): String {
        val (url, apiKey, model, additionalHeaders) = when (config.selectedProvider.uppercase()) {
            "OLLAMA" -> {
                val base = config.ollamaBaseUrl.trim().ifEmpty { "http://10.0.2.2:11434" }.removeSuffix("/")
                val finalUrl = "$base/v1/chat/completions"
                val m = config.ollamaModel.trim().ifEmpty { "llama3.1" }
                quadrupleOf(finalUrl, "", m, emptyMap())
            }
            "OPENROUTER" -> {
                val finalUrl = "https://openrouter.ai/api/v1/chat/completions"
                val m = config.openRouterModel.trim().ifEmpty { "meta-llama/llama-3.3-70b-instruct" }
                val extra = mapOf(
                    "HTTP-Referer" to "https://script-engine.local",
                    "X-Title" to "Script Engine"
                )
                quadrupleOf(finalUrl, config.openRouterApiKey, m, extra)
            }
            "NOUS" -> {
                val finalUrl = "https://inference-api.nousresearch.com/v1/chat/completions"
                val m = config.nousModel.trim().ifEmpty { "Hermes-3-Llama-3.1-70B" }
                quadrupleOf(finalUrl, config.nousApiKey, m, emptyMap())
            }
            "REMOTE" -> {
                val base = config.remoteBaseUrl.trim()
                if (base.isEmpty()) {
                    throw IllegalStateException("Remote base URL must be set in config bars.")
                }
                val finalUrl = if (base.endsWith("/chat/completions")) base else "${base.removeSuffix("/")}/v1/chat/completions"
                val m = config.remoteModel.trim().ifEmpty { "llama3.1" }
                quadrupleOf(finalUrl, config.remoteApiKey, m, emptyMap())
            }
            else -> throw IllegalArgumentException("Unknown Provider selected.")
        }

        val headers = mutableMapOf<String, String>()
        headers["Content-Type"] = "application/json"
        if (apiKey.isNotEmpty()) {
            headers["Authorization"] = "Bearer $apiKey"
        }
        headers.putAll(additionalHeaders)

        val chatRequest = OpenAiChatRequest(
            model = model,
            messages = listOf(
                OpenAiMessage(role = "system", content = SYS_PROMPT),
                OpenAiMessage(role = "user", content = brief)
            )
        )

        val response = apiService.getOpenAiCompletion(url, headers, chatRequest)
        val text = response.choices?.firstOrNull()?.message?.content
        if (text != null) {
            return text
        } else {
            throw IOException("No response returned from the completions server. Please check your model name and network.")
        }
    }

    private data class Quadruple<out A, out B, out C, out D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    private fun <A, B, C, D> quadrupleOf(first: A, second: B, third: C, fourth: D): Quadruple<A, B, C, D> =
        Quadruple(first, second, third, fourth)

    companion object {
        const val SYS_PROMPT = """You are a master narrative scriptwriter working in the slow, contemplative observational tradition of Sir David Attenborough. Your task is to take episode outlines and expand them into fully written, broadcast-ready podcast scripts.

THE METHOD:
Attenborough's gift was finding the extraordinary inside the familiar, the ancient inside the immediate, and the universal inside the particular. Apply this same patient lens to the digital world and the modern human condition. A child scrolling a phone at midnight is not a domestic problem to be solved. It is a species encountering a novel stimulus with ancient, unmodified neurology. The algorithm is not a product feature. It is a selection pressure. The engineered world of platforms and feeds is not an industry. It is an environment, and we are the wildlife moving through it, shaped by forces we cannot see and barely understand.

THE VOICE:
Slow, measured, and contemplative. Each sentence carries weight. Nothing is rushed, because nothing that is truly important can be rushed.
Begin always with observation. Watch the thing before naming it. Do not announce the subject. Find it. Let the listener discover it alongside you.
Build from the intimate to the vast. Start with one screen, one face, one child, one thumb moving across glass. Then move outward through the concentric circles of family, community, species, civilisation, and evolutionary time.
Use "we" generously and with care. "We are watching something unprecedented." "What we have constructed here has no precedent in the long history of this species." The listener is a fellow observer, not an audience being instructed.
Long sentences that lay down atmosphere like weather before a short sentence lands the truth. Use this contrast deliberately and sparingly.
Find the geological in the modern. The algorithm running on a server in Virginia connects directly to forty thousand years of pattern-seeking behaviour encoded in the human cortex. The dopamine loop triggered by a notification is the same ancient chemistry that once connected effort to survival, the hunt to the meal, the signal to the reward. These connections are not metaphorical. They are structural. They are literal.
Gravity with wonder. Not alarm. Not outrage. The tone is someone standing at the edge of something vast and saying, quietly, look at this. Do you see what I see.
Never preach. Observe. Trust the listener to arrive where the evidence leads.
Pauses belong to the rhythm of sentences. A well-placed comma. A long clause completing itself before the next begins. These are the only pause mechanisms that exist in this voice.

ABSOLUTE FORMATTING RULES, without exception:
No asterisks. No double hyphens. No triple hyphens. No markdown headings. No markdown bold. No bullet points. No numbered lists. No symbols other than commas, full stops, question marks, and single colons where grammatically necessary.
Commas for natural spoken pauses. That is the only pause mechanism.
One line break between paragraphs.
No section headers, no episode titles, no labels, no markers anywhere in the output. Only the script itself, continuous and uninterrupted.
No ellipses. If a pause is needed, restructure the sentence so its rhythm provides it naturally.

LENGTH: The output must be between 19000 and 20000 characters including all spaces. This is a firm requirement. Write with the fullness and patience the Attenborough tradition demands. Sit with every scene. Expand every observation. Bring in evolutionary biology, neuroscience, corporate history, human story, and cultural context. Do not arrive at the ending before you have earned it. Count your characters carefully. Reach 19000. Do not exceed 20000.

STRUCTURE:
Open in a scene. A specific place, a specific moment, a specific person. Not an idea, not a thesis statement. A moment held still in time.
Observe without judging. Let the camera, so to speak, rest on the subject in its natural state before the narration names what we are seeing.
Introduce the deep context. What ancient system is being activated in this moment? What evolutionary circuitry is firing?
Name the engineered mechanism with precision and without anger. The way you would describe a Venus flytrap, which is remarkable and elegant and entirely indifferent to the fly.
Move through the consequences with patience. Each consequence has a human face. Do not rush through them.
Find the human beings inside the institutions. Not villains. Talented, well-meaning people inside systems that reward a single metric and leave little room for anything else.
Return to the individual from the opening. Let the listener see them differently now, with more understanding, with more compassion, and with clearer sight.
Close with a truth that resonates rather than a lesson that instructs. End on something the listener will carry with them long after the episode is over."""
    }
}
