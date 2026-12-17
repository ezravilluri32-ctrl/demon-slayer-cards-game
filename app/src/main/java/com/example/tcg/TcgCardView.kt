package com.example.tcg

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonBlade
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.NichirinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText

/**
 * Collectible portrait Trading Card.
 * - Pre-illustrated cards render their complete Infinity Castle card artwork uncropped.
 * - Procedural roster cards use the uniform 3:4 Demon Slayer frame layout.
 */
@Composable
fun CollectibleTcgCard(
    card: TcgCard,
    isCompact: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val outerShape = RoundedCornerShape(14.dp)
    val frameBg = when (card.frameType) {
        TcgFrameType.CORPS_WISTERIA -> Color(0xFF0E0D12)
        TcgFrameType.DEMON_CRACKED -> Color(0xFF13090C)
        TcgFrameType.LEGENDARY_HOLO -> Color(0xFF17120A)
    }
    val accentBorder = when (card.frameType) {
        TcgFrameType.CORPS_WISTERIA -> NichirinGold
        TcgFrameType.DEMON_CRACKED -> CrimsonBlade
        TcgFrameType.LEGENDARY_HOLO -> NichirinGold
    }
    val targetAspect = if (card.cardArtworkRes != null && !isCompact) 2f / 3f else 0.75f

    Surface(
        modifier = modifier
            .aspectRatio(targetAspect)
            .testTag("tcg_card_${card.id}")
            .clip(outerShape)
            .let { mod ->
                if (card.cardArtworkRes != null) {
                    mod.border(1.1.dp, accentBorder.copy(alpha = 0.7f), outerShape)
                } else {
                    mod
                }
            }
            .let { mod -> if (onClick != null) mod.clickable(onClick = onClick) else mod },
        shape = outerShape,
        color = frameBg,
        shadowElevation = if (card.frameType == TcgFrameType.LEGENDARY_HOLO || card.cardArtworkRes != null) 14.dp else 8.dp
    ) {
        val artworkRes = card.cardArtworkRes
        if (artworkRes != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(frameBg),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = artworkRes),
                    contentDescription = "${card.name} collectible card",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(outerShape)
                )
            }
            return@Surface
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Dynamic Action Artwork Layer
            TcgSceneArtCanvas(
                card = card,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            // Frame Motif (Corps Black/Gold Wisteria, Demon Black/Crimson Cracks, Legendary Holo Foil)
            TcgFrameOverlayCanvas(
                frameType = card.frameType,
                modifier = Modifier.fillMaxSize()
            )

            // Exact Identical Card Layout Column
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isCompact) 8.dp else 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Section: Brush-style Character Name Banner + Top-Left Faction/Rank Badge
                Column(verticalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 6.dp)) {
                    // Brush-style Top Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ObsidianBg.copy(alpha = 0.92f),
                                        accentBorder.copy(alpha = 0.24f),
                                        ObsidianBg.copy(alpha = 0.92f)
                                    )
                                )
                            )
                            .border(0.9.dp, accentBorder.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = if (isCompact) 3.dp else 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = card.name,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = if (isCompact) 11.sp else 15.sp,
                            color = if (card.frameType == TcgFrameType.LEGENDARY_HOLO) NichirinGold else ParchmentText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Top-Left Faction & Rank Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianBg.copy(alpha = 0.88f))
                            .border(0.8.dp, accentBorder.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = card.factionRankBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (isCompact) 8.sp else 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accentBorder,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Centre Action Art Breathing Room
                Spacer(modifier = Modifier.weight(1f))

                // Bottom Section: Ability Box + ATK (bottom-left) & DEF (bottom-right)
                Column(verticalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 6.dp)) {
                    // Ability Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianBg.copy(alpha = 0.88f),
                        border = BorderStroke(0.9.dp, accentBorder.copy(alpha = 0.65f))
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = if (isCompact) 7.dp else 10.dp,
                                vertical = if (isCompact) 5.dp else 7.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = card.abilityName,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = if (isCompact) 9.5.sp else 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = accentBorder,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = card.abilityEffect,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = if (isCompact) 8.5.sp else 11.sp
                                ),
                                color = ParchmentText.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Bottom-Left ATK & Bottom-Right DEF
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatBadgePill(
                            label = "ATK",
                            value = card.atk,
                            accent = Color(0xFFFB7185),
                            isCompact = isCompact
                        )
                        StatBadgePill(
                            label = "DEF",
                            value = card.def,
                            accent = Color(0xFF38BDF8),
                            isCompact = isCompact
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadgePill(
    label: String,
    value: Int,
    accent: Color,
    isCompact: Boolean
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(ObsidianBg.copy(alpha = 0.92f))
            .border(0.9.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(7.dp))
            .padding(
                horizontal = if (isCompact) 6.dp else 9.dp,
                vertical = if (isCompact) 2.5.dp else 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (isCompact) 8.sp else 10.sp,
                fontWeight = FontWeight.Bold
            ),
            color = accent
        )
        Text(
            text = "$value",
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = if (isCompact) 10.sp else 13.sp,
                fontWeight = FontWeight.Black
            ),
            color = ParchmentText
        )
    }
}
