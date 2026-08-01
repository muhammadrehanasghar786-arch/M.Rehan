package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.api.GeminiContent
import com.example.data.api.GeminiGenerationConfig
import com.example.data.api.GeminiPart
import com.example.data.api.GeminiParsedStoryAnalysis
import com.example.data.api.GeminiRequest
import com.example.data.api.RetrofitClient
import com.example.data.db.SavedPromptDao
import com.example.data.engine.GeminiPromptEngine
import com.example.data.model.SavedPromptEntity
import com.example.data.model.StoryAnalysisResult
import com.example.data.model.UrduTextOption
import com.squareup.moshi.JsonAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ThumbnailRepository(private val dao: SavedPromptDao) {

    val allSavedPrompts: Flow<List<SavedPromptEntity>> = dao.getAllSavedPrompts()
    val favoritePrompts: Flow<List<SavedPromptEntity>> = dao.getFavoritePrompts()

    fun searchPrompts(query: String): Flow<List<SavedPromptEntity>> = dao.searchPrompts(query)

    suspend fun savePrompt(
        storyTitle: String,
        storySnippet: String,
        result: StoryAnalysisResult
    ): Long = withContext(Dispatchers.IO) {
        val adapter: JsonAdapter<List<UrduTextOption>> = RetrofitClient.moshiParser.adapter(
            com.squareup.moshi.Types.newParameterizedType(
                List::class.java,
                UrduTextOption::class.java
            )
        )
        val urduJson = adapter.toJson(result.urduTextOptions)

        val entity = SavedPromptEntity(
            storyTitle = storyTitle.ifBlank { "Story Analysis" },
            storySnippet = storySnippet.take(120),
            dominantEmotion = result.dominantEmotion,
            generatedPrompt = result.generatedPrompt,
            negativePrompt = result.negativePrompt,
            urduTextsJson = urduJson,
            timePeriod = result.timePeriod,
            clickableScene = result.clickableScene
        )
        dao.insertPrompt(entity)
    }

    suspend fun toggleFavorite(entity: SavedPromptEntity) = withContext(Dispatchers.IO) {
        dao.updatePrompt(entity.copy(isFavorite = !entity.isFavorite))
    }

    suspend fun deletePrompt(id: Long) = withContext(Dispatchers.IO) {
        dao.deletePromptById(id)
    }

    suspend fun analyzeStory(
        storyText: String,
        lighting: String = "Natural Story Lighting",
        emotionPreference: String? = null
    ): StoryAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val systemPrompt = """
                    You are the world's best AI YouTube Story Thumbnail Designer and Visual Storytelling Expert.
                    Analyze the user's story and respond with a JSON object containing:
                    {
                      "hero": "Detailed hero description (age, gender, clothing, emotional expression)",
                      "villain": "Detailed villain or secondary character description",
                      "timePeriod": "Historical period and location",
                      "location": "Specific location description",
                      "mainConflict": "Core conflict",
                      "dominantEmotion": "Fear | Shock | Mystery | Sadness | Hope | Greed | Betrayal | Love | Sacrifice | Anger | Revenge | Wonder",
                      "highestStakes": "Highest stakes statement",
                      "clickableScene": "Single most clickable scene description without spoiling ending",
                      "generatedPrompt": "Full AI Image Prompt adhering to rules: highly detailed semi-realistic digital illustration, character details, emotional expressions, authentic historical clothing, natural lighting, clean 16:9 widescreen composition with empty space for YouTube text overlay",
                      "urduTexts": [
                         {"urduText": "بادشاہ کا آخری راز", "transliteration": "Badshah Ka Aakhri Raaz", "englishMeaning": "The King's Final Secret", "styleType": "Mysterious"},
                         {"urduText": "محل کا خوفناک سچ", "transliteration": "Mahal Ka Khofnak Sach", "englishMeaning": "The Palace's Terrifying Truth", "styleType": "Shocking"},
                         {"urduText": "دوست یا غدار؟", "transliteration": "Dost Ya Gaddar?", "englishMeaning": "Friend or Traitor?", "styleType": "Suspenseful"},
                         {"urduText": "وہ رات کیا ہوا؟", "transliteration": "Woh Raat Kya Hua?", "englishMeaning": "What Happened That Night?", "styleType": "High-Stakes"},
                         {"urduText": "قسمت کا دردناک موڑ", "transliteration": "Qismat Ka Dardnak Mor", "englishMeaning": "Painful Twist of Fate", "styleType": "Emotional"}
                      ]
                    }
                """.trimIndent()

                val userPrompt = "User Story:\n$storyText\n\nLighting preference: $lighting. Emotion preference: ${emotionPreference ?: "Detect from story"}"

                val request = GeminiRequest(
                    contents = listOf(
                        GeminiContent(parts = listOf(GeminiPart(text = userPrompt)))
                    ),
                    systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt))),
                    generationConfig = GeminiGenerationConfig(
                        temperature = 0.3f,
                        responseMimeType = "application/json"
                    )
                )

                val response = RetrofitClient.service.analyzeStory(apiKey, request)
                val jsonString = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (!jsonString.isNullOfBlank()) {
                    val adapter = RetrofitClient.moshiParser.adapter(GeminiParsedStoryAnalysis::class.java)
                    val parsed = adapter.fromJson(jsonString)
                    if (parsed != null && parsed.generatedPrompt.isNotBlank()) {
                        val urduOptions = parsed.urduTexts.mapIndexed { idx, item ->
                            UrduTextOption(
                                id = idx + 1,
                                urduText = item.urduText,
                                transliteration = item.transliteration,
                                EnglishMeaning = item.englishMeaning,
                                styleType = item.styleType
                            )
                        }
                        return@withContext StoryAnalysisResult(
                            hero = parsed.hero,
                            villain = parsed.villain,
                            timePeriod = parsed.timePeriod,
                            location = parsed.location,
                            mainConflict = parsed.mainConflict,
                            dominantEmotion = parsed.dominantEmotion,
                            highestStakes = parsed.highestStakes,
                            clickableScene = parsed.clickableScene,
                            generatedPrompt = parsed.generatedPrompt,
                            urduTextOptions = urduOptions
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("ThumbnailRepository", "Gemini API call failed, falling back to local engine", e)
            }
        }

        // Local Rule Engine Fallback
        return@withContext GeminiPromptEngine.analyzeAndGenerate(
            story = storyText,
            preferredLighting = lighting,
            preferredEmotion = emotionPreference
        )
    }
}

private fun String?.isNullOfBlank(): Boolean = this == null || this.isBlank()
