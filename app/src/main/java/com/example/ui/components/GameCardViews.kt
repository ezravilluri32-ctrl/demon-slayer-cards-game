package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BreathingSuit
import com.example.game.CardType
import com.example.game.GameCard
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.CrimsonBlade
import com.example.ui.theme.NichirinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.WaterPrimary

private val CardStockWhite = Color(0xFFFAF8F4)
private val CardInkBlack = Color(0xFF111116)

fun suitIconVector(suit: BreathingSuit): ImageVector = when (suit) {
    BreathingSuit.WATER -> Icons.Rounded.WaterDrop
    BreathingSuit.FLAME -> Icons.Rounded.LocalFireDepartment
    BreathingSuit.THUNDER -> Icons.Rounded.Bolt
    BreathingSuit.BEAST -> Icons.Rounded.Pets
    BreathingSuit.DEMON -> Icons.Rounded.DarkMode
}

/**
 * Crisp outlined card numeral/badge (thick black ink stroke + pure white fill)
 * matching the bold physical card typography in the reference artwork.
 */
@Composable
private fun OutlinedCardText(
    text: String,
    fontSize: TextUnit,
    strokeWidth: Float = 7f,
    fillColor: Color = CardStockWhite,
    modifier: Modifier = Modifier
) {
    val baseStyle = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = fontSize,
        lineHeight = fontSize,
        textAlign = TextAlign.Center
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = baseStyle.copy(
                drawStyle = Stroke(width = strokeWidth, join = StrokeJoin.Round)
            ),
            color = CardInkBlack,
            maxLines = 1
        )
        Text(
            text = text,
            style = baseStyle,
            color = fillColor,
            maxLines = 1
        )
    }
}

@Composable
fun BreathingCardView(
    card: GameCard,
    cardWidth: Dp,
    cardHeight: Dp,
    isPlayable: Boolean,
    isSelected: Boolean,
    isNewlyDrawn: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String = "card_${card.uid}"
) {
    val liftY by animateDpAsState(
        targetValue = when {
            isSelected -> (-16).dp
            isNewlyDrawn -> (-8).dp
            isPlayable -> (-4).dp
            else -> 0.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardLift"
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "cardScale"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (isPlayable || isSelected) 1f else 0.56f,
        label = "cardAlpha"
    )

    val outerHighlightBorder = when {
        isSelected -> WaterPrimary
        isPlayable && card.suit == BreathingSuit.DEMON -> CrimsonBlade
        isPlayable -> NichirinGold
        else -> Color(0xFFD6D3CE)
    }
    val outerShape = RoundedCornerShape(13.dp)
    val innerShape = RoundedCornerShape(9.dp)
    val frameInset = if (cardWidth >= 110.dp) 5.dp else 4.dp

    val cornerFontSize = when {
        card.badgeLabel.length > 2 -> if (cardWidth >= 110.dp) 11.sp else 9.5.sp
        cardWidth >= 110.dp -> 15.sp
        else -> 13.sp
    }
    val centerFontSize = when {
        card.type == CardType.HASHIRA -> if (cardWidth >= 110.dp) 26.sp else 21.sp
        card.type == CardType.MOON4 || card.type == CardType.BURN -> if (cardWidth >= 110.dp) 28.sp else 23.sp
        cardWidth >= 140.dp -> 46.sp
        cardWidth >= 110.dp -> 34.sp
        else -> 28.sp
    }

    Surface(
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight)
            .offset(y = liftY)
            .scale(scale)
            .alpha(cardAlpha)
            .testTag(testTagName)
            .semantics {
                contentDescription = "${card.suit.displayName} ${card.badgeLabel}, ${card.title}"
            }
            .clip(outerShape)
            .border(
                width = if (isSelected) 2.4.dp else if (isPlayable) 1.6.dp else 0.8.dp,
                color = outerHighlightBorder,
                shape = outerShape
            )
            .clickable(onClick = onClick),
        shape = outerShape,
        shadowElevation = if (isSelected) 14.dp else if (isPlayable) 9.dp else 4.dp,
        color = CardStockWhite
    ) {
        // Pure-white physical card margin framing the patterned inner card face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(frameInset)
                .clip(innerShape)
        ) {
            val artworkRes = card.cardArtworkRes
            if (artworkRes != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CardInkBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = artworkRes),
                        contentDescription = card.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Crisp UNO corner index badge (top-left) so suit & rank stay readable in hand
                CornerIndexBadge(
                    card = card,
                    fontSize = cornerFontSize,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 4.dp, top = 4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(card.suit.deepColor.copy(alpha = 0.92f))
                        .border(0.9.dp, NichirinGold.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )

                // Inverted bottom-right corner index badge
                CornerIndexBadge(
                    card = card,
                    fontSize = cornerFontSize,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 4.dp, bottom = 4.dp)
                        .graphicsLayer { rotationZ = 180f }
                        .clip(RoundedCornerShape(6.dp))
                        .background(card.suit.deepColor.copy(alpha = 0.92f))
                        .border(0.9.dp, NichirinGold.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )
                return@Box
            }

            CardArtworkCanvas(card = card, modifier = Modifier.fillMaxSize())

            // Top-Left Classic Corner Index
            CornerIndexBadge(
                card = card,
                fontSize = cornerFontSize,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 5.dp, top = 4.dp)
            )

            // Bottom-Right Inverted (180°) Corner Index — authentic tabletop card touch!
            CornerIndexBadge(
                card = card,
                fontSize = cornerFontSize,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 5.dp, bottom = 4.dp)
                    .graphicsLayer { rotationZ = 180f }
            )

            // Center Oval Focal Content
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (card.characterArt != null && card.type != CardType.DEFLECT && card.type != CardType.BLITZ) {
                    // Character crest subtly framed behind bold outlined rank/kanji
                    CharacterCrestAvatar(
                        characterId = card.characterArt,
                        size = (cardWidth * 0.48f).coerceIn(38.dp, 64.dp),
                        isActive = card.suit == BreathingSuit.DEMON,
                        modifier = Modifier.alpha(0.88f)
                    )
                }

                when (card.type) {
                    CardType.NUMBER -> {
                        OutlinedCardText(
                            text = card.badgeLabel,
                            fontSize = centerFontSize,
                            strokeWidth = if (cardWidth >= 110.dp) 9f else 7.5f
                        )
                    }
                    CardType.BURN -> {
                        OutlinedCardText(
                            text = "+2",
                            fontSize = centerFontSize,
                            strokeWidth = 8.5f,
                            fillColor = Color(0xFFFEF08A)
                        )
                    }
                    CardType.MOON4 -> {
                        OutlinedCardText(
                            text = "滅",
                            fontSize = centerFontSize,
                            strokeWidth = 9f,
                            fillColor = CardStockWhite
                        )
                    }
                    CardType.HASHIRA -> {
                        OutlinedCardText(
                            text = "滅",
                            fontSize = centerFontSize,
                            strokeWidth = 9f,
                            fillColor = NichirinGold
                        )
                    }
                    // DEFLECT & BLITZ bold graphics are drawn directly on CardArtworkCanvas
                    CardType.DEFLECT, CardType.BLITZ -> Unit
                }
            }

            // Crisp micro-tag for Villain BDA or Named Technique on the bottom-left edge
            if (card.villainPower != null || cardWidth >= 140.dp) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 4.dp, bottom = 4.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(CardInkBlack.copy(alpha = 0.80f))
                        .border(0.6.dp, NichirinGold.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (card.villainPower != null) "BDA" else card.title,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                        color = NichirinGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CornerIndexBadge(
    card: GameCard,
    fontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (card.type) {
            CardType.DEFLECT -> {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(CardInkBlack.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        tint = CardStockWhite,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            CardType.BLITZ -> {
                OutlinedCardText(
                    text = "⚡",
                    fontSize = fontSize,
                    strokeWidth = 5f,
                    fillColor = NichirinGold
                )
            }
            CardType.BURN, CardType.MOON4 -> {
                OutlinedCardText(
                    text = card.badgeLabel,
                    fontSize = fontSize,
                    strokeWidth = 6f
                )
                Text(
                    text = "Draw",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 7.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = CardStockWhite
                )
            }
            else -> {
                OutlinedCardText(
                    text = if (card.type == CardType.HASHIRA) "W" else card.badgeLabel,
                    fontSize = fontSize,
                    strokeWidth = 6f
                )
            }
        }
    }
}

@Composable
fun DrawPileCardView(
    deckCount: Int,
    canDraw: Boolean,
    drawStack: Int,
    cardWidth: Dp,
    cardHeight: Dp,
    onDrawClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outerShape = RoundedCornerShape(13.dp)
    val innerShape = RoundedCornerShape(9.dp)
    val borderColor = when {
        drawStack > 0 && canDraw -> CrimsonBlade
        canDraw -> NichirinGold
        else -> Color(0xFFD6D3CE)
    }

    // Layered stack look mimicking a physical deck of cards on the table
    Box(modifier = modifier.size(cardWidth + 4.dp, cardHeight + 4.dp)) {
        // Subtle card stack layers underneath
        Box(
            modifier = Modifier
                .size(cardWidth, cardHeight)
                .offset(x = 3.dp, y = 3.dp)
                .clip(outerShape)
                .background(Color(0xFFB5B2AC))
        )
        Box(
            modifier = Modifier
                .size(cardWidth, cardHeight)
                .offset(x = 1.5.dp, y = 1.5.dp)
                .clip(outerShape)
                .background(Color(0xFFE2DFDA))
        )

        Surface(
            modifier = Modifier
                .size(cardWidth, cardHeight)
                .testTag("draw_pile_button")
                .semantics { contentDescription = "Draw card from Corps Supply, $deckCount remaining" }
                .clip(outerShape)
                .border(if (canDraw) 1.8.dp else 1.dp, borderColor, outerShape)
                .clickable(enabled = canDraw, onClick = onDrawClick),
            shape = outerShape,
            shadowElevation = if (canDraw) 9.dp else 3.dp,
            color = CardStockWhite
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.5.dp)
                    .clip(innerShape)
            ) {
                CorpsDeckBackArt(modifier = Modifier.fillMaxSize())

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "滅",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NichirinGold,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(CardInkBlack.copy(alpha = 0.85f))
                            .border(
                                0.8.dp,
                                if (drawStack > 0) CrimsonBlade else NichirinGold.copy(alpha = 0.6f),
                                RoundedCornerShape(999.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (drawStack > 0) "Draw +$drawStack" else stringResource(R.string.label_cards_left, deckCount),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = if (drawStack > 0) Color(0xFFFCA5A5) else CardStockWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BreathingStylePill(
    suit: BreathingSuit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(suit.deepColor.copy(alpha = 0.94f))
            .border(1.dp, suit.primaryColor.copy(alpha = 0.75f), RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = suitIconVector(suit),
            contentDescription = null,
            tint = suit.primaryColor,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "${suit.displayName} Breathing",
            style = MaterialTheme.typography.labelMedium,
            color = ParchmentText
        )
    }
}

@Composable
fun EmptyHandHint(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = NichirinGold,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "All forms exhausted — Victory achieved!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
