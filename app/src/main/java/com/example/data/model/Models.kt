package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

/**
 * Primary data model representing a fully analyzed story and generated YouTube thumbnail prompt.
 */
data class StoryAnalysisResult(
    val hero: String = "",
    val villain: String = "",
    val supportingCharacters: String = "",
    val timePeriod: String = "",
    val location: String = "",
    val mainConflict: String = "",
    val dominantEmotion: String = "Shock", // Fear, Shock, Mystery, Sadness, Hope, Greed, Betrayal, Love, Sacrifice, Anger, Revenge, Wonder
    val highestStakes: String = "",
    val clickableScene: String = "",
    val generatedPrompt: String = "",
    val negativePrompt: String = "No movie poster style, no close-up faces, no dramatic camera angles, no camera lens effects, no extreme perspective, no fish-eye view, no cropped heads, no cut hands, no extra fingers, no extra limbs, no duplicate characters, no blurry faces, no deformed anatomy, no modern clothing, no modern buildings, no watermark, no logo, no text inside image, no random glowing effects, no cluttered composition, no low quality.",
    val urduTextOptions: List<UrduTextOption> = emptyList(),
    val englishHookOptions: List<UrduTextOption> = emptyList(),
    val previewImageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class UrduTextOption(
    val id: Int,
    val urduText: String = "",        // e.g. "بادشاہ کا آخری راز"
    val transliteration: String = "", // e.g. "Badshah Ka Aakhri Raaz"
    val EnglishMeaning: String = "",  // e.g. "The King's Final Secret"
    val englishHook: String = "",     // e.g. "THE KING'S FINAL SECRET"
    val styleType: String = "High-CTR" // "Mysterious", "Shocking", "Emotional", "High-Stakes", "Suspenseful"
)

/**
 * Room Entity for saved thumbnail prompt history.
 */
@Entity(tableName = "saved_prompts")
data class SavedPromptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val storyTitle: String,
    val storySnippet: String,
    val dominantEmotion: String,
    val generatedPrompt: String,
    val negativePrompt: String,
    val urduTextsJson: String, // Serialized list of UrduTextOption
    val timePeriod: String,
    val clickableScene: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

/**
 * Sample story preset for quick testing and inspiration.
 */
data class StoryPreset(
    val id: String,
    val title: String,
    val genre: String,
    val emotion: String,
    val storyText: String,
    val iconName: String = "Book"
)
