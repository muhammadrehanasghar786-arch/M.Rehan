package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Nightlife
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.StoryPreset
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary

val SAMPLE_STORY_PRESETS = listOf(
    StoryPreset(
        id = "royal_betrayal",
        title = "Royal Betrayal",
        genre = "Historical",
        emotion = "Shock",
        storyText = "In the 18th century Mughal kingdom, the wise old King was about to declare his youngest humble prince as heir. However, during a grand banquet, the royal minister secretly poured a mysterious green poison into the golden cup. Just as the prince raised the cup, an old loyal soldier barged in through the palace gates holding a sealed royal scroll proving the minister's treason.",
        iconName = "Castle"
    ),
    StoryPreset(
        id = "village_secret",
        title = "Village Chest Secret",
        genre = "Mystery",
        emotion = "Mystery",
        storyText = "A poor orphan boy named Rahat lived in a quiet ancient village. One stormy night, while seeking shelter inside a ruined mud hut, he tripped over an iron lock buried under dirt. Digging it up, he opened a heavily carved wooden chest to find a glowing golden medallion with the royal family seal and a letter signed by the deceased king.",
        iconName = "HomeWork"
    ),
    StoryPreset(
        id = "folk_horror",
        title = "Forbidden Forest Shrine",
        genre = "Horror",
        emotion = "Fear",
        storyText = "A humble farmer wandered into the dark black forest looking for his lost cattle at midnight. Deep inside the misty woods, he stumbled upon a centuries-old overgrown stone shrine where a hooded witch was whispering incantations over a glowing antique mirror reflecting his own lost ancestor's face.",
        iconName = "Nightlife"
    ),
    StoryPreset(
        id = "desert_nomad",
        title = "Desert Caravanserai",
        genre = "Adventure",
        emotion = "Greed",
        storyText = "In the harsh Thar desert, a wandering fakir offered a lost merchant shelter. At midnight, as the merchant pretended to sleep, he noticed the fakir unrolling an ancient silk map pointing to a lost city of gold hidden beneath the dunes.",
        iconName = "Landscape"
    ),
    StoryPreset(
        id = "mother_sacrifice",
        title = "Mother's Sacrifice",
        genre = "Drama",
        emotion = "Sacrifice",
        storyText = "An elderly widowed mother gave up her last family heirloom silver ring to pay off the ruthless village moneylender so her brave soldier son wouldn't be sent to the frontline without armor.",
        iconName = "Psychology"
    )
)

@Composable
fun PresetStorySelector(
    onSelectPreset: (StoryPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoFixHigh,
                contentDescription = null,
                tint = SleekPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "QUICK STORY PRESETS",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = SleekPrimary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(SAMPLE_STORY_PRESETS, key = { it.id }) { preset ->
                Card(
                    modifier = Modifier
                        .width(180.dp)
                        .clickable { onSelectPreset(preset) }
                        .testTag("preset_card_${preset.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = getIconForName(preset.iconName),
                                contentDescription = null,
                                tint = SleekPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Surface(
                                color = SleekPrimary.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = preset.genre,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SleekPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = preset.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = preset.storyText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

private fun getIconForName(name: String): ImageVector {
    return when (name) {
        "Castle" -> Icons.Default.Castle
        "HomeWork" -> Icons.Default.HomeWork
        "Nightlife" -> Icons.Default.Nightlife
        "Landscape" -> Icons.Default.Landscape
        else -> Icons.Default.Psychology
    }
}
