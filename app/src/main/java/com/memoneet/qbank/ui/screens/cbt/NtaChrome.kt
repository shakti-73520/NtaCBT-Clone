package com.memoneet.qbank.ui.screens.cbt

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.memoneet.qbank.domain.model.CbtModalMessage
import com.memoneet.qbank.ui.components.rememberAssetBitmapSync
import com.memoneet.qbank.ui.viewmodel.CbtEngine

/** Exact palette tokens from web-simulator/src/styles/nta-cbt.css */
object NtaColors {
    val Navy = Color(0xFF012B55)
    val DarkBar = Color(0xFF2B2E33)
    val Primary = Color(0xFF337AB7)
    val PrimaryBorder = Color(0xFF2E6DA4)
    val Success = Color(0xFF5CB85C)
    val SuccessBorder = Color(0xFF4CAE4C)
    val Warning = Color(0xFFF0AD4E)
    val WarningBorder = Color(0xFFEEA236)
    val Danger = Color(0xFFD9534F)
    val DangerBorder = Color(0xFFD43F3A)
    val Info = Color(0xFF5BC0DE)
    val InfoBorder = Color(0xFF46B8DA)
    val TimerBlue = Color(0xFF0098DA)
    val TimerRed = Color(0xFFFF0000)
    val OrangeText = Color(0xFFF37021)
    val Border = Color(0xFFCCCCCC)
    val BorderDark = Color(0xFF333333)
    val Text = Color(0xFF333333)
    val Muted = Color(0xFF555555)
    val StripBg = Color(0xFFF5F5F5)
    val SectionTabsBg = Color(0xFFE9EFF5)
    val SectionTabsBorder = Color(0xFFC9D6E2)
    val SectionTabBorder = Color(0xFFB5C6D6)
    val HeaderDivider = Color(0xFFE5E5E5)
    val FooterNavy = Color(0xFF012B55)
    val DisabledBg = Color(0xFFE5E5E5)
    val CardBg = Color(0xFFF7F7F7)
}

/**
 * Thin, space-efficient NTA brand header containing:
 * - Official government logos (150g, NTA_logo, moe1, akam)
 * - Orientation toggle button (Landscape <-> Portrait) right in the NTA row
 * - Home button to return safely to Question Bank / Test Config
 */
@Composable
fun NtaBrandHeader(
    isLandscape: Boolean,
    onToggleOrientation: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logo150g = rememberAssetBitmapSync("nta-assets/150g.png")
    val logoNta = rememberAssetBitmapSync("nta-assets/NTA_logo.png")
    val logoMoe = rememberAssetBitmapSync("nta-assets/moe1.png")
    val logoAkam = rememberAssetBitmapSync("nta-assets/akam.png")

    Surface(
        color = Color.White,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isLandscape) 12.dp else 6.dp)
                ) {
                    val logoHeight = if (isLandscape) 26.dp else 24.dp
                    listOf(
                        logo150g to "150 Years of Celebrating The Mahatma",
                        logoNta to "National Testing Agency",
                        logoMoe to "Ministry of Education",
                        logoAkam to "Azadi Ka Amrit Mahotsav"
                    ).forEach { (bmp, desc) ->
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = desc,
                                contentScale = ContentScale.FillHeight,
                                modifier = Modifier.height(logoHeight)
                            )
                        }
                    }
                }

                // Right-side compact controls in the thin NTA row: Portrait/Landscape toggle + Home
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Surface(
                        color = NtaColors.DarkBar,
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .clickable(onClick = onToggleOrientation)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isLandscape) Icons.Default.StayCurrentPortrait else Icons.Default.StayCurrentLandscape,
                                contentDescription = if (isLandscape) "Switch to Portrait" else "Switch to Landscape",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isLandscape) "Portrait" else "Landscape",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    IconButton(onClick = onHomeClick) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Return Home",
                            tint = NtaColors.Navy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(NtaColors.HeaderDivider)
            )
        }
    }
}

/**
 * Slim unified subject-chips + timer row (no candidate name, no avatar, no language selector).
 * Places subject chips on the left (horizontally scrollable) and the live countdown timer at the right end.
 */
@Composable
fun NtaSubjectTimerBar(
    subjects: List<String>,
    activeSubject: String,
    remainingSeconds: Int,
    onSwitchSubject: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val (formatted, isEnding) = CbtEngine.formatRemainingTime(remainingSeconds)
    val chipList = subjects.ifEmpty { listOf(activeSubject) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(NtaColors.SectionTabsBg)
            .border(width = 1.dp, color = NtaColors.SectionTabsBorder)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            chipList.forEach { subj ->
                val isActive = subj.equals(activeSubject, ignoreCase = true)
                Surface(
                    color = if (isActive) NtaColors.Primary else Color.White,
                    border = BorderStroke(
                        1.dp,
                        if (isActive) NtaColors.PrimaryBorder else NtaColors.SectionTabBorder
                    ),
                    shape = RoundedCornerShape(4.dp),
                    modifier = if (onSwitchSubject != null) {
                        Modifier.clickable { onSwitchSubject(subj) }
                    } else {
                        Modifier
                    }
                ) {
                    Text(
                        text = subj.uppercase(),
                        color = if (isActive) Color.White else NtaColors.Navy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Live countdown timer pinned to the right end of the subject chip row
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(if (isEnding) NtaColors.TimerRed else NtaColors.TimerBlue)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = "Remaining time",
                tint = Color.White,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = formatted,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                letterSpacing = 0.4.sp,
                maxLines = 1
            )
        }
    }
}

enum class NtaButtonVariant(val bg: Color, val border: Color, val fg: Color) {
    PRIMARY(NtaColors.Primary, NtaColors.PrimaryBorder, Color.White),
    SUCCESS(NtaColors.Success, NtaColors.SuccessBorder, Color.White),
    WARNING(NtaColors.Warning, NtaColors.WarningBorder, Color.White),
    DANGER(NtaColors.Danger, NtaColors.DangerBorder, Color.White),
    DEFAULT(Color.White, NtaColors.Border, NtaColors.Text)
}

/** Exact Bootstrap 3 sharp-cornered NTA action button (0.dp border radius). */
@Composable
fun NtaButton(
    text: String,
    variant: NtaButtonVariant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    large: Boolean = false
) {
    val alpha = if (enabled) 1f else 0.55f
    Surface(
        color = variant.bg.copy(alpha = alpha),
        border = BorderStroke(1.dp, variant.border.copy(alpha = alpha)),
        shape = RoundedCornerShape(0.dp),
        modifier = modifier.clickable(enabled = enabled, onClick = onClick)
    ) {
        Text(
            text = text.uppercase(),
            color = variant.fg.copy(alpha = alpha),
            fontSize = if (large) 13.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = if (large) 18.dp else 10.dp,
                vertical = if (large) 10.dp else 7.dp
            )
        )
    }
}

@Composable
fun NtaFooter(compact: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(NtaColors.FooterNavy)
            .padding(horizontal = 12.dp, vertical = if (compact) 4.dp else 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "© All Rights Reserved - National Testing Agency (CBT Practice Simulator)",
            color = Color.White,
            fontSize = if (compact) 10.sp else 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun NtaModalDialog(
    message: CbtModalMessage,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(2.dp),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = message.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NtaColors.Text
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = message.body,
                    fontSize = 14.sp,
                    color = NtaColors.Muted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                NtaButton(
                    text = "OK",
                    variant = NtaButtonVariant.PRIMARY,
                    onClick = onDismiss,
                    large = true
                )
            }
        }
    }
}
