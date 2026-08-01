package com.example.data.engine

import com.example.data.model.StoryAnalysisResult
import com.example.data.model.UrduTextOption

/**
 * Intelligent Story Analysis and YouTube Story Thumbnail Prompt Generator Engine.
 * Formulates detailed, rule-compliant AI Image Prompts and 5 Urdu Thumbnail Text options
 * based on deep story analysis.
 */
object GeminiPromptEngine {

    fun analyzeAndGenerate(
        story: String,
        preferredLighting: String = "Natural Story Lighting",
        preferredEmotion: String? = null,
        artStyleModifier: String = "Highly detailed semi-realistic digital illustration"
    ): StoryAnalysisResult {
        val lower = story.lowercase()

        // 1. Detect Time Period & Setting
        val timePeriod = when {
            lower.contains("king") || lower.contains("royal") || lower.contains("palace") || lower.contains("empire") || lower.contains("crown") -> "Historical Kingdom / Royal Era"
            lower.contains("village") || lower.contains("hut") || lower.contains("farmer") || lower.contains("panchayat") -> "Traditional Ancient Rural Village"
            lower.contains("desert") || lower.contains("caravan") || lower.contains("nomad") || lower.contains("oasis") -> "Historical Arid Desert Oasis"
            lower.contains("jungle") || lower.contains("forest") || lower.contains("shrine") || lower.contains("haunted") -> "Mysterious Ancient Forest"
            lower.contains("soldier") || lower.contains("war") || lower.contains("battlefield") || lower.contains("fort") -> "Historical Battlefield Fort"
            else -> "Traditional Historical Era"
        }

        // 2. Identify Characters & Occupations
        val hero = when {
            lower.contains("poor boy") || lower.contains("orphan") -> "Young impoverished boy in ragged coarse linen shirt, disheveled hair, wide earnest eyes"
            lower.contains("king") -> "Middled-aged regal monarch wearing traditional embroidered silk royal robes, jeweled crown, weathered expressive face"
            lower.contains("prince") -> "Young noble prince in ceremonial embroidered tunic, anxious expressive face"
            lower.contains("soldier") || lower.contains("warrior") -> "Battle-worn soldier in authentic iron armor plating, scarred expressive face, tense posture"
            lower.contains("farmer") -> "Aged humble farmer in simple cotton tunic, weathered wrinkled face, calloused hands"
            lower.contains("saint") || lower.contains("fakir") -> "Elderly revered fakir in simple coarse saffron/white cloak, long grey beard, serene yet intense gaze"
            lower.contains("merchant") -> "Wealthy merchant in patterned silk turban and vest, shocked open-mouthed expression"
            else -> "Central protagonist in era-appropriate authentic historical attire, expressive emotional face"
        }

        val villainOrSupporting = when {
            lower.contains("poison") || lower.contains("traitor") || lower.contains("minister") -> "A shadowy court minister standing in half-shadow, clutching a sealed scroll or vial"
            lower.contains("witch") || lower.contains("demon") || lower.contains("ghost") -> "A mysterious veiled figure holding an ancient glowing talisman"
            lower.contains("thief") || lower.contains("robber") -> "A hooded bandit clutching a stolen wooden chest with a broken lock"
            lower.contains("mother") || lower.contains("old woman") -> "An anxious elderly mother in simple traditional shawl, tearful eyes"
            else -> "Secondary supporting character interacting naturally in the background"
        }

        // 3. Determine Dominant Emotion
        val emotion = preferredEmotion ?: when {
            lower.contains("fear") || lower.contains("ghost") || lower.contains("haunted") || lower.contains("darkness") -> "Fear"
            lower.contains("betray") || lower.contains("poison") || lower.contains("secret") || lower.contains("lie") -> "Shock"
            lower.contains("chest") || lower.contains("treasure") || lower.contains("gold") -> "Greed"
            lower.contains("sad") || lower.contains("cry") || lower.contains("death") || lower.contains("loss") -> "Sadness"
            lower.contains("sacrifice") || lower.contains("save") || lower.contains("mother") -> "Sacrifice"
            lower.contains("vengeance") || lower.contains("enemy") || lower.contains("kill") -> "Revenge"
            else -> "Mystery"
        }

        // 4. Select Single Clickable Scene
        val clickableScene = when (emotion) {
            "Shock" -> "The dramatic turning point scene where the protagonist discovers an open wooden chest containing a mysterious sealed letter, gasping in utter shock while an ally stands in disbelief."
            "Fear" -> "The suspenseful moment as the hero stumbles upon an ancient forbidden shrine at dusk, holding a flickering torch illuminating a sinister shadow ahead."
            "Sadness" -> "The emotional scene where the protagonist kneels in front of an old mud hut holding a torn golden medallion, tearful expression filled with grief."
            "Sacrifice" -> "The intense high-stakes moment where the hero hands over a secret key to save his family, resolute yet tearful expression."
            "Revenge" -> "The dramatic confrontational moment as the hero stands at the courtyard gates, pointing at a hidden royal emblem uncovered under dusty rags."
            else -> "The climax scene where the protagonist uncovers a long-hidden secret room lit by a solitary oil lamp, revealing an intriguing ancient artifact."
        }

        // 5. Build Complete AI Prompt adhering strictly to all prompt guidelines
        val promptText = buildString {
            append("A $artStyleModifier designed specifically for a YouTube story thumbnail. ")
            append("SCENE: $clickableScene ")
            append("CHARACTERS: Main hero is $hero. Secondary character is $villainOrSupporting. ")
            append("EMOTION & EXPRESSIONS: Dominant emotion is $emotion. All characters exhibit intense, authentic facial expressions and expressive body language reinforcing $emotion. Eyes wide, realistic mouth contours, storytelling postures. ")
            append("ENVIRONMENT & TIME PERIOD: $timePeriod, authentic historical setting with rich atmospheric background, rustic wooden textures, stone courtyard, or traditional architecture matching the story. ")
            append("LIGHTING & MOOD: $preferredLighting, soft directional lighting illuminating the faces and main interaction point while leaving dramatic soft shadows in the background. ")
            append("COMPOSITION: Clean 16:9 widescreen layout. Human emotions and character interactions take visual priority. The main subject is positioned with clean storytelling balance, leaving uncluttered dark/neutral space on one side specifically reserved for YouTube title overlay. ")
            append("STYLE & DETAIL: Highly detailed semi-realistic artwork, clean linework, realistic human anatomy, vibrant yet natural color palette, intricate clothing textures. High contrast storytelling visual.")
        }

        val negativePrompt = "No movie poster style, no close-up portraits, no camera lens effects, no extreme camera perspective, no fish-eye view, no cropped heads, no cut off hands, no extra fingers, no extra limbs, no duplicate characters, no blurry faces, no deformed anatomy, no modern clothing, no modern buildings, no watermarks, no logos, no text inside image, no random glowing energy, no cluttered composition, no low quality, no oversaturated poster typography."

        // 6. Generate 5 Short English YouTube Thumbnail Text Overlay Hooks (2-5 words each)
        val textHookOptions = generateTextOptionsForEmotion(emotion, lower)

        return StoryAnalysisResult(
            hero = hero,
            villain = villainOrSupporting,
            supportingCharacters = "Villagers / Guards in background",
            timePeriod = timePeriod,
            location = "Story Location Scene",
            mainConflict = "Deep mystery and unrevealed secret conflict",
            dominantEmotion = emotion,
            highestStakes = "Uncovering the truth before it is lost forever",
            clickableScene = clickableScene,
            generatedPrompt = promptText,
            negativePrompt = negativePrompt,
            urduTextOptions = textHookOptions,
            englishHookOptions = textHookOptions
        )
    }

    private fun generateTextOptionsForEmotion(emotion: String, storyLower: String): List<UrduTextOption> {
        return when {
            storyLower.contains("king") || storyLower.contains("royal") -> listOf(
                UrduTextOption(1, "بادشاہ کا آخری راز", "Badshah Ka Aakhri Raaz", "The King's Final Secret", "THE KING'S FINAL SECRET", "Mysterious"),
                UrduTextOption(2, "محل کا خوفناک سچ", "Mahal Ka Khofnak Sach", "The Palace's Terrifying Truth", "SHOCKING PALACE SECRET!", "Shocking"),
                UrduTextOption(3, "دوست یا غدار؟", "Dost Ya Gaddar?", "Friend or Traitor?", "FRIEND OR TRAITOR?", "Suspenseful"),
                UrduTextOption(4, "وہ رات کیا ہوا؟", "Woh Raat Kya Hua?", "What Happened That Night?", "WHAT HAPPENED THAT NIGHT?", "High-Stakes"),
                UrduTextOption(5, "قسمت کا دردناک موڑ", "Qismat Ka Dardnak Mor", "Painful Twist of Fate", "THE UNTOLD TRUTH!", "Emotional")
            )
            storyLower.contains("village") || storyLower.contains("poor") -> listOf(
                UrduTextOption(1, "غریب لڑکے کا راز", "Ghareeb Ladke Ka Raaz", "The Poor Boy's Secret", "THE SECRET IN THE CHEST!", "Mysterious"),
                UrduTextOption(2, "گاؤں کی خوفناک سچائی", "Gaon Ki Khofnak Sachai", "The Village's Terrifying Truth", "SHOCKING VILLAGE REVELATION!", "Shocking"),
                UrduTextOption(3, "صندوق میں کیا تھا؟", "Sandook Mein Kya Tha?", "What Was Inside the Chest?", "NEVER OPEN THIS CHEST!", "Suspenseful"),
                UrduTextOption(4, "ماں کا آخری فیصلہ", "Maan Ka Aakhri Faisla", "Mother's Final Decision", "MOTHER's SACRIFICE!", "Emotional"),
                UrduTextOption(5, "سچی کہانی کا سچ", "Sachi Kahani Ka Sach", "Truth of the True Story", "THE FORBIDDEN TRUTH!", "High-Stakes")
            )
            else -> listOf(
                UrduTextOption(1, "خوفناک انکشاف!", "Khofnak Inkashaf!", "Terrifying Revelation!", "TERRIFYING REVELATION!", "Shocking"),
                UrduTextOption(2, "وہ سچ جو چھپایا گیا", "Woh Sach Jo Chupaya Gaya", "The Truth That Was Hidden", "THE HIDDEN TRUTH EXPOSED!", "Mysterious"),
                UrduTextOption(3, "آخری رات کی کہانی", "Aakhri Raat Ki Kahani", "Story of the Final Night", "WHAT HAPPENED LAST NIGHT?", "Suspenseful"),
                UrduTextOption(4, "قسمت کا عبرتناک انجام", "Qismat Ka Ibratnak Anjam", "Tragic Fate Outcome", "DO NOT WATCH ALONE!", "Emotional"),
                UrduTextOption(5, "دھوکے کی دردناک داستان", "Dhoke Ki Dardnak Dastan", "Painful Tale of Betrayal", "THE FATAL BETRAYAL!", "High-Stakes")
            )
        }
    }
}
