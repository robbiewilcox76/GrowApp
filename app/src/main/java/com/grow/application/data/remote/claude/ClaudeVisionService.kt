package com.grow.application.data.remote.claude

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import java.io.ByteArrayOutputStream
import java.io.File

data class PlantIdentificationRequest(
    val scientificName: String,
    val commonNames: List<String>,
    val confidence: String,
    val likelyVarieties: List<String>,
    val plantFamily: String,
    val description: String,
    val identificationNotes: String
)

data class PlantCareInsight(
    val watering: String,
    val light: String,
    val feedback: String
)

@Serializable
private data class ClaudeMessage(
    val role: String,
    val content: List<ClaudeContent>
)

@Serializable
private data class ClaudeContent(
    val type: String,
    val text: String? = null,
    val source: ImageSource? = null
)

@Serializable
private data class ImageSource(
    val type: String,
    @SerialName("media_type")
    val mediaType: String,
    val data: String
)

@Serializable
private data class ClaudeRequest(
    val model: String,
    @SerialName("max_tokens")
    val maxTokens: Int,
    val system: String,
    val messages: List<ClaudeMessage>
)

class ClaudeVisionService(private val apiKey: String) {
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            setLevel(HttpLoggingInterceptor.Level.BODY)
        })
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    suspend fun identifyPlant(imageFile: File): PlantIdentificationRequest {
        val compressedBase64 = compressImage(imageFile)
        val response = callClaude(compressedBase64)
        return parseResponse(response)
    }

    suspend fun analyzePlant(
        plantName: String,
        scientificName: String,
        location: String,
        sowDateMillis: Long,
        careHistory: List<String>,
        photoFile: File? = null,
        userNotes: String = ""
    ): PlantCareInsight {
        val userMessage = buildCareAnalysisPrompt(
            plantName, scientificName, location, sowDateMillis, careHistory, userNotes
        )
        val response = callClaude(userMessage, photoFile)
        return parseCareResponse(response)
    }

    private fun compressImage(imageFile: File): String {
        Log.d("ClaudeVision", "Original file size: ${imageFile.length() / 1024 / 1024}MB")

        val options = BitmapFactory.Options()
        // Scale down at decode time (more efficient)
        options.inSampleSize = 4 // Load 1/4 resolution

        val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath, options)
            ?: throw Exception("Failed to decode bitmap")

        Log.d("ClaudeVision", "Bitmap dimensions: ${bitmap.width}x${bitmap.height}")

        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 40, outputStream)
        val compressed = outputStream.toByteArray()

        Log.d("ClaudeVision", "Compressed JPEG size: ${compressed.size / 1024 / 1024}MB")

        val base64 = Base64.encodeToString(compressed, Base64.NO_WRAP)
        Log.d("ClaudeVision", "Base64 encoded size: ${base64.length / 1024 / 1024}MB")

        bitmap.recycle()

        return base64
    }

    private suspend fun callClaude(base64Image: String): String = withContext(Dispatchers.IO) {
        val request = ClaudeRequest(
            model = "claude-haiku-4-5-20251001",
            maxTokens = 1024,
            system = SYSTEM_PROMPT,
            messages = listOf(
                ClaudeMessage(
                    role = "user",
                    content = listOf(
                        ClaudeContent(
                            type = "image",
                            source = ImageSource(
                                type = "base64",
                                mediaType = "image/jpeg",
                                data = base64Image
                            )
                        ),
                        ClaudeContent(
                            type = "text",
                            text = "Identify this plant. Respond in JSON format only, with no additional text."
                        )
                    )
                )
            )
        )

        val requestBody = json.encodeToString(request).toRequestBody("application/json".toMediaType())

        val httpRequest = okhttp3.Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2023-06-01")
            .post(requestBody)
            .build()

        client.newCall(httpRequest).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Claude API error: ${response.code} ${response.message}")
            }
            response.body?.string() ?: throw Exception("Empty response from Claude")
        }
    }

    private suspend fun callClaude(userMessage: String, photoFile: File?): String = withContext(Dispatchers.IO) {
        val contentList = mutableListOf<ClaudeContent>()

        if (photoFile != null && photoFile.exists()) {
            try {
                val base64Image = compressImage(photoFile)
                contentList.add(
                    ClaudeContent(
                        type = "image",
                        source = ImageSource(
                            type = "base64",
                            mediaType = "image/jpeg",
                            data = base64Image
                        )
                    )
                )
            } catch (e: Exception) {
                Log.w("ClaudeVision", "Failed to compress image, skipping photo: ${e.message}")
            }
        }

        contentList.add(ClaudeContent(type = "text", text = userMessage))

        val request = ClaudeRequest(
            model = "claude-haiku-4-5-20251001",
            maxTokens = 1024,
            system = CARE_ANALYSIS_PROMPT,
            messages = listOf(ClaudeMessage(role = "user", content = contentList))
        )

        val requestBody = json.encodeToString(request).toRequestBody("application/json".toMediaType())

        val httpRequest = okhttp3.Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2023-06-01")
            .post(requestBody)
            .build()

        client.newCall(httpRequest).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Claude API error: ${response.code} ${response.message}")
            }
            response.body?.string() ?: throw Exception("Empty response from Claude")
        }
    }

    private fun buildCareAnalysisPrompt(
        plantName: String,
        scientificName: String,
        location: String,
        sowDateMillis: Long,
        careHistory: List<String>,
        userNotes: String
    ): String {
        val sowDate = java.text.SimpleDateFormat("MMM d, yyyy").format(java.util.Date(sowDateMillis))
        val locationFormatted = when (location) {
            "grow_light" -> "Grow Light"
            "sunny_window" -> "Sunny Window"
            "shade" -> "Shade"
            else -> location
        }

        val historySection = if (careHistory.isNotEmpty()) {
            "Care history:\n" + careHistory.joinToString("\n")
        } else {
            "No care history yet."
        }

        val notesSection = if (userNotes.isNotBlank()) {
            "User notes: $userNotes"
        } else {
            ""
        }

        return """
Plant Information:
- Name: $plantName
- Scientific name: $scientificName
- Location: $locationFormatted
- Sown: $sowDate

$historySection

$notesSection

Based on this plant information and the photo if provided, generate care recommendations in JSON format.
        """.trimIndent()
    }

    private fun parseCareResponse(responseJson: String): PlantCareInsight {
        return try {
            val parsed = json.parseToJsonElement(responseJson).jsonObject
            val content = parsed["content"]?.jsonArray?.get(0)?.jsonObject
            val text = content?.get("text")?.jsonPrimitive?.content
                ?: throw Exception("No text content in response")

            val jsonStr = if (text.contains("{")) {
                text.substringAfter("{").substringBeforeLast("}").let { "{$it}" }
            } else {
                text
            }

            val result = json.parseToJsonElement(jsonStr).jsonObject
            PlantCareInsight(
                watering = result["watering"]?.jsonPrimitive?.content
                    ?: throw Exception("Missing watering"),
                light = result["light"]?.jsonPrimitive?.content
                    ?: throw Exception("Missing light"),
                feedback = result["feedback"]?.jsonPrimitive?.content
                    ?: throw Exception("Missing feedback")
            )
        } catch (e: Exception) {
            throw Exception("Failed to parse Claude care response: ${e.message}\nResponse: $responseJson")
        }
    }

    private fun parseResponse(responseJson: String): PlantIdentificationRequest {
        return try {
            val parsed = json.parseToJsonElement(responseJson).jsonObject
            val content = parsed["content"]?.jsonArray?.get(0)?.jsonObject
            val text = content?.get("text")?.jsonPrimitive?.content
                ?: throw Exception("No text content in response")

            // Extract JSON from response (Claude might wrap it)
            val jsonStr = if (text.contains("{")) {
                text.substringAfter("{").substringBeforeLast("}").let { "{$it}" }
            } else {
                text
            }

            val result = json.parseToJsonElement(jsonStr).jsonObject
            PlantIdentificationRequest(
                scientificName = result["scientificName"]?.jsonPrimitive?.content
                    ?: throw Exception("Missing scientificName"),
                commonNames = try {
                    result["commonNames"]?.jsonArray?.map { it.jsonPrimitive.content } ?: emptyList()
                } catch (e: Exception) {
                    emptyList()
                },
                confidence = result["confidence"]?.jsonPrimitive?.content
                    ?: throw Exception("Missing confidence"),
                likelyVarieties = try {
                    result["likelyVarieties"]?.jsonArray?.map { it.jsonPrimitive.content } ?: emptyList()
                } catch (e: Exception) {
                    emptyList()
                },
                plantFamily = result["plantFamily"]?.jsonPrimitive?.content ?: "",
                description = result["description"]?.jsonPrimitive?.content ?: "",
                identificationNotes = result["identificationNotes"]?.jsonPrimitive?.content ?: ""
            )
        } catch (e: Exception) {
            throw Exception("Failed to parse Claude response: ${e.message}\nResponse: $responseJson")
        }
    }

    companion object {
        private const val SYSTEM_PROMPT = """
You are an expert botanist and plant identification specialist. Your task is to identify plants from images with high accuracy.

When provided with a plant image, you MUST respond with ONLY a valid JSON object in this exact format (no additional text, no markdown, no explanation):

{
  "scientificName": "Genus species (e.g., Solanum lycopersicum)",
  "commonNames": ["Common Name 1", "Common Name 2"],
  "confidence": "high|medium|low",
  "likelyVarieties": ["Variety 1", "Variety 2"],
  "plantFamily": "Family name (e.g., Solanaceae)",
  "description": "Brief description of plant characteristics observed",
  "identificationNotes": "Why you're confident or any caveats about identification"
}

Rules:
- scientificName is REQUIRED and must be valid binomial nomenclature
- confidence must be one of: high, medium, or low
- If you cannot identify the plant, still return this structure with "Unknown species" and confidence="low"
- commonNames and likelyVarieties must be arrays
- All fields must be strings or arrays of strings
- RESPOND ONLY WITH JSON, NO OTHER TEXT
"""

        private const val CARE_ANALYSIS_PROMPT = """
You are an expert plant care specialist and horticulturist. Based on the plant information and care history provided (and optionally a photo), generate personalized plant care recommendations.

You MUST respond with ONLY a valid JSON object in this exact format (no additional text, no markdown, no explanation):

{
  "watering": "Specific watering recommendation (frequency, soil moisture)",
  "light": "Specific light requirement recommendation",
  "feedback": "General health assessment and observations (2-3 sentences)"
}

Rules:
- All three fields (watering, light, feedback) are REQUIRED
- Watering should be practical and specific (e.g., "Water every 3-4 days, allow soil to dry slightly between waterings")
- Light should include intensity and duration guidance
- Feedback should provide an overall assessment of the plant's condition if visible in photo, or general expectations for the species
- RESPOND ONLY WITH JSON, NO OTHER TEXT
"""
    }
}
