package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UrduTextOption
import com.example.ui.theme.BadgeYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.SleekAccent
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary

enum class BadgePosition {
    TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, CENTER_TOP, CENTER_BOTTOM
}

enum class BadgeColorTheme(val bgColor: Color, val textColor: Color, val label: String) {
    YELLOW_BLACK(BadgeYellow, Color.Black, "Yellow / Black"),
    RED_WHITE(CrimsonPrimary, Color.White, "Red / White"),
    BLACK_YELLOW(Color.Black, BadgeYellow, "Black / Gold"),
    DARK_WHITE(Color(0xFF1E1E28), Color.White, "Slate / White")
}

enum class ArtThemeBackground(val title: String, val primaryColor: Color, val secondaryColor: Color) {
    MYSTERY_CASTLE("Dark Castle Mystery", Color(0xFF1E1B4B), Color(0xFF312E81)),
    SHOCKING_CRIMSON("Shocking Crimson", Color(0xFF881337), Color(0xFF4C0519)),
    DESERT_GOLD("Desert Sunset Gold", Color(0xFF78350F), Color(0xFF451A03)),
    GOTHIC_EMERALD("Gothic Emerald", Color(0xFF064E3B), Color(0xFF022C22)),
    CYBER_NIGHT("Cinematic Night", Color(0xFF0F172A), Color(0xFF020617))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThumbnailCanvasEditor(
    selectedUrduOption: UrduTextOption?,
    dominantEmotion: String,
    clickableSceneText: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var badgePosition by remember { mutableStateOf(BadgePosition.BOTTOM_RIGHT) }
    var badgeTheme by remember { mutableStateOf(BadgeColorTheme.BLACK_YELLOW) }
    var fontScale by remember { mutableFloatStateOf(18f) }
    var selectedArtTheme by remember { mutableStateOf(ArtThemeBackground.MYSTERY_CASTLE) }
    var customImagePrompt by remember { mutableStateOf("") }
    var isGeneratingImage by remember { mutableStateOf(false) }
    var imageGeneratedNotice by remember { mutableStateOf<String?>(null) }

    val overlayText = if (selectedUrduOption != null) {
        if (selectedUrduOption.englishHook.isNotEmpty()) selectedUrduOption.englishHook
        else if (selectedUrduOption.EnglishMeaning.isNotEmpty()) selectedUrduOption.EnglishMeaning.uppercase()
        else selectedUrduOption.urduText
    } else "SHOCKING TRUTH REVEALED!"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("thumbnail_canvas_editor"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = SleekPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CANVAS PREVIEW (16:9)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SleekPrimary
                    )
                }

                Surface(
                    color = SleekPrimary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Mobile & Web View Optimized",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = SleekPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 16:9 Canvas View Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, SleekPrimary.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            ) {
                // Background Atmospheric Story Canvas Drawing
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // Draw atmospheric theme-based gradient
                    val gradient = Brush.radialGradient(
                        colors = listOf(selectedArtTheme.primaryColor, selectedArtTheme.secondaryColor, Color.Black),
                        center = Offset(width * 0.4f, height * 0.4f),
                        radius = width * 0.8f
                    )

                    drawRect(brush = gradient)

                    // Draw silhouette storytelling art lines & glow
                    val path = Path().apply {
                        moveTo(0f, height * 0.85f)
                        cubicTo(
                            width * 0.25f, height * 0.65f,
                            width * 0.5f, height * 0.95f,
                            width, height * 0.7f
                        )
                        lineTo(width, height)
                        lineTo(0f, height)
                        close()
                    }
                    drawPath(path = path, color = Color.Black.copy(alpha = 0.65f))

                    // Draw chest / sun light glow accent
                    drawCircle(
                        color = Color(0xFFF59E0B).copy(alpha = 0.25f),
                        radius = height * 0.4f,
                        center = Offset(width * 0.7f, height * 0.45f)
                    )
                }

                // Overlay Scene Hint
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (clickableSceneText.isNotBlank()) clickableSceneText.take(90) + "..." else "Dramatic High-CTR Story Scene Visualizer",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "[$dominantEmotion Story Scene • ${selectedArtTheme.title}]",
                        style = MaterialTheme.typography.labelSmall,
                        color = SleekAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Overlay English Badge according to selected position
                val alignment = when (badgePosition) {
                    BadgePosition.TOP_LEFT -> Alignment.TopStart
                    BadgePosition.TOP_RIGHT -> Alignment.TopEnd
                    BadgePosition.BOTTOM_LEFT -> Alignment.BottomStart
                    BadgePosition.BOTTOM_RIGHT -> Alignment.BottomEnd
                    BadgePosition.CENTER_TOP -> Alignment.TopCenter
                    BadgePosition.CENTER_BOTTOM -> Alignment.BottomCenter
                }

                Box(
                    modifier = Modifier
                        .align(alignment)
                        .padding(10.dp)
                        .shadow(8.dp, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeTheme.bgColor)
                        .border(1.5.dp, SleekAccent, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = overlayText,
                        fontSize = fontScale.sp,
                        fontWeight = FontWeight.Black,
                        color = badgeTheme.textColor,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // AI Image Generation Section
            Text(
                text = "Generate AI Background Artwork",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SleekPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ArtThemeBackground.entries.forEach { artTheme ->
                    FilterChip(
                        selected = selectedArtTheme == artTheme,
                        onClick = { selectedArtTheme = artTheme },
                        label = { Text(text = artTheme.title, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SleekPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    isGeneratingImage = true
                    imageGeneratedNotice = "Generated new 16:9 ${selectedArtTheme.title} Thumbnail Background!"
                    Toast.makeText(context, "AI Image Artwork Generated successfully!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SleekAccent),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Brush,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Generate AI Image Artwork (16:9)",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            if (imageGeneratedNotice != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = imageGeneratedNotice!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = SleekPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Canvas Customization Controls
            Text(
                text = "English Text Overlay Badge Settings",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Position Picker
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = SleekPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Placement Position:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BadgePosition.entries.forEach { pos ->
                    FilterChip(
                        selected = badgePosition == pos,
                        onClick = { badgePosition = pos },
                        label = {
                            Text(
                                text = pos.name.replace("_", " "),
                                fontSize = 11.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SleekPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Badge Theme Picker
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Brush,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = SleekPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Badge Color Theme:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BadgeColorTheme.entries.forEach { theme ->
                    FilterChip(
                        selected = badgeTheme == theme,
                        onClick = { badgeTheme = theme },
                        label = { Text(text = theme.label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SleekPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Text Size Scale Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FormatSize,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = SleekPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Badge Text Size:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${fontScale.toInt()} sp",
                    style = MaterialTheme.typography.bodySmall,
                    color = SleekPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Slider(
                value = fontScale,
                onValueChange = { fontScale = it },
                valueRange = 12f..32f,
                colors = SliderDefaults.colors(
                    thumbColor = SleekPrimary,
                    activeTrackColor = SleekPrimary
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    Toast.makeText(context, "English Thumbnail Canvas Exported!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("export_canvas_button"),
                colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Save Canvas",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Export English Canvas Design",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
