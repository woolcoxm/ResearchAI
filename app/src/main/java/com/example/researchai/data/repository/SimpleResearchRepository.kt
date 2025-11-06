package com.example.researchai.data.repository

import com.example.researchai.data.api.DeepSeekApi
import com.example.researchai.data.api.SerperApi
import com.example.researchai.data.api.SerperRequest
import com.example.researchai.data.model.Message
import com.example.researchai.data.model.ResearchReport
import com.example.researchai.security.ApiKeyType
import com.example.researchai.security.SecureKeyManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

class SimpleResearchRepository @Inject constructor(
    private val serperApi: SerperApi,
    private val deepSeekApi: DeepSeekApi,
    private val secureKeyManager: SecureKeyManager,
    private val moshi: Moshi
) {

    suspend fun performResearch(query: String): Result<ResearchReport> = withContext(Dispatchers.IO) {
        try {
            if (!secureKeyManager.hasApiKey(ApiKeyType.SERPER) || !secureKeyManager.hasApiKey(ApiKeyType.DEEPSEEK)) {
                return@withContext Result.success(createDemoReport(query))
            }

            // Step 1: Generate a detailed outline
            val researchOutline = generateResearchOutline(query)

            // Step 2: Write each section of the paper individually, with fresh context
            val writtenSections = researchOutline.map { section ->
                async {
                    val searchResults = serperApi.search(SerperRequest(q = section, num = 5))
                    val snippets = searchResults.organic.take(5).joinToString("\n") { it.snippet }
                    writeSection(section, snippets)
                }
            }.awaitAll()

            // Step 3: (Content-First) Assemble the final paper as pure Markdown text
            val detailedAnalysis = writtenSections.joinToString("\n\n")

            // Step 4: (Structure-Second) Extract the summary and key points from the final paper
            val structuredData = extractStructuredData(detailedAnalysis)

            Result.success(
                ResearchReport(
                    summary = structuredData.summary,
                    keyPoints = structuredData.keyPoints,
                    detailedAnalysis = detailedAnalysis
                )
            )

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun generateResearchOutline(query: String): List<String> {
        val prompt = "Generate a detailed, academic-style outline for a research paper on \"$query\". Include 5-7 distinct sections. Return a JSON array of strings."
        return executeJsonQuery(prompt)
    }

    private suspend fun writeSection(sectionTitle: String, snippets: String): String {
        val prompt = "Write a detailed, university-level section for a research paper on the topic: \"$sectionTitle\". Use these snippets:\n$snippets. This section should be multiple paragraphs long and formatted in rich Markdown."
        val content = executeTextQuery(prompt, "You are an expert academic writer.")
        return "## $sectionTitle\n\n$content"
    }

    private suspend fun extractStructuredData(fullReport: String): ExtractedData {
        val prompt = """
            Analyze the following research paper.
            Based on the text, provide a concise summary and extract the 5-7 most important key findings.

            Paper:
            $fullReport

            Return a JSON object with two keys:
            1. "summary": A 2-3 sentence summary of the paper.
            2. "key_points": A JSON array of strings representing the key findings.
        """.trimIndent()

        val response = deepSeekApi.chatCompletions(createDeepSeekRequest(prompt, "You are an assistant that only returns valid JSON."))
        val content = response.choices.firstOrNull()?.message?.content ?: "{}"
        return parseExtractedData(content)
    }

    private suspend fun executeTextQuery(prompt: String, systemPrompt: String): String {
        val response = deepSeekApi.chatCompletions(createDeepSeekRequest(prompt, systemPrompt))
        return response.choices.firstOrNull()?.message?.content ?: ""
    }

    private suspend fun executeJsonQuery(prompt: String): List<String> {
        val response = deepSeekApi.chatCompletions(createDeepSeekRequest(prompt, "You are an assistant that only returns valid JSON."))
        val content = response.choices.firstOrNull()?.message?.content ?: "[]"
        return parseJsonArray(content)
    }
    
    private fun createDeepSeekRequest(prompt: String, systemPrompt: String) =
        com.example.researchai.data.model.DeepSeekRequest(
            messages = listOf(
                Message(role = "system", content = systemPrompt),
                Message(role = "user", content = prompt)
            )
        )

    private fun createDemoReport(query: String) = ResearchReport(
        summary = "This is a demo report for: $query.",
        keyPoints = listOf("Demo reports are shown when API keys are not configured."),
        detailedAnalysis = "## Demo Report\nThis is a demonstration. Please add your Serper and DeepSeek API keys."
    )

    private fun parseJsonArray(jsonResponse: String): List<String> {
        val cleanJson = jsonResponse.replace("```json", "").replace("```", "").trim()
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        val adapter = moshi.adapter<List<String>>(type)
        return adapter.fromJson(cleanJson) ?: emptyList()
    }
    
    private data class ExtractedData(val summary: String, val keyPoints: List<String>)

    private fun parseExtractedData(jsonString: String): ExtractedData {
        try {
            val cleanedJson = jsonString.replace("```json", "").replace("```", "").trim()
            val jsonObject = JSONObject(cleanedJson)
            val summary = jsonObject.optString("summary", "No summary provided.")
            val keyPointsArray = jsonObject.optJSONArray("key_points") ?: JSONArray()
            val keyPoints = (0 until keyPointsArray.length()).map { keyPointsArray.optString(it, "") }
            return ExtractedData(summary, keyPoints)
        } catch (e: Exception) {
            return ExtractedData("Failed to parse AI response.", listOf("The AI returned a response that could not be understood."))
        }
    }
}
