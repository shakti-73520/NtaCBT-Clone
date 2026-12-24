package com.memoneet.qbank.ui.screens.cbt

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.domain.model.CbtExamConfig
import com.memoneet.qbank.domain.model.CbtModalMessage
import com.memoneet.qbank.ui.components.rememberAssetBitmapSync

/**
 * 100% identical replica of web-simulator/src/components/LoginView.tsx
 */
@Composable
fun CbtLoginView(
    config: CbtExamConfig,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Slim paper info strip (no candidate name row)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF3F3F3))
                .border(width = 1.dp, color = Color(0xFFD9D9D9))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Computer, contentDescription = null, tint = NtaColors.Navy, modifier = Modifier.size(20.dp))
                Text(
                    text = config.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = NtaColors.Navy
                )
            }
            Text(
                text = config.paperLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NtaColors.OrangeText
            )
        }

        // Blue gradient login canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF062B52), Color(0xFF0F447A), Color(0xFF062B52))
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = NtaColors.StripBg,
                shape = RoundedCornerShape(0.dp),
                shadowElevation = 10.dp,
                modifier = Modifier.widthIn(max = 390.dp).fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
                    Text(
                        text = "Login (Demo)",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NtaColors.Text
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color(0xFFDDDDDD))
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Username", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NtaColors.Text)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NtaColors.DisabledBg)
                            .border(1.dp, NtaColors.Border)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("127.0.0.1", fontSize = 13.sp, color = Color(0xFF666666))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Password", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NtaColors.Text)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NtaColors.DisabledBg)
                            .border(1.dp, NtaColors.Border)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("**********", fontSize = 13.sp, color = Color(0xFF666666))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    NtaButton(
                        text = "LOGIN",
                        variant = NtaButtonVariant.PRIMARY,
                        onClick = onLogin,
                        large = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Click Login To proceed",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NtaColors.OrangeText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * 100% identical replica of web-simulator/src/components/InstructionsView.tsx
 */
@Composable
fun CbtInstructionsView(
    config: CbtExamConfig,
    onProceed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var accepted by remember { mutableStateOf(false) }
    var showWarn by remember { mutableStateOf(false) }

    val logo1 = rememberAssetBitmapSync("nta-assets/QuizIcons/Logo1.png")
    val logo2 = rememberAssetBitmapSync("nta-assets/QuizIcons/Logo2.png")
    val logo3 = rememberAssetBitmapSync("nta-assets/QuizIcons/Logo3.png")
    val logo4 = rememberAssetBitmapSync("nta-assets/QuizIcons/Logo4.png")
    val logo5 = rememberAssetBitmapSync("nta-assets/QuizIcons/Logo5.png")

    Column(modifier = modifier.fillMaxSize().background(Color.White)) {
        // Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF0F2F5))
                .border(1.dp, Color(0xFFDCDCDC))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GENERAL INSTRUCTIONS",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = NtaColors.Navy
            )
            Text(
                text = "${config.durationMinutes} min",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NtaColors.Primary
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Please read the instructions carefully",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = NtaColors.Text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            InstructionHeading("General Instructions:")
            Text("1. Total duration of ${config.title} is ${config.durationMinutes} min.", fontSize = 13.sp, color = NtaColors.Text)
            Text(
                "2. The clock will be set at the server. The countdown timer in the top right corner of screen will display the remaining time available for you to complete the examination. When the timer reaches zero, the examination will end by itself.",
                fontSize = 13.sp, color = NtaColors.Text
            )
            Text(
                "3. The Questions Palette displayed on the right side of screen will show the status of each question using one of the following symbols:",
                fontSize = 13.sp, color = NtaColors.Text
            )

            Column(
                modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LegendRow(logo1, "You have not visited the question yet.")
                LegendRow(logo2, "You have not answered the question.")
                LegendRow(logo3, "You have answered the question.")
                LegendRow(logo4, "You have NOT answered the question, but have marked the question for review.")
                LegendRow(logo5, "The question(s) \"Answered and Marked for Review\" will be considered for evaluation.")
            }

            Text(
                "4. You can click on the \">\" arrow which appears to the left of question palette to collapse the question palette thereby maximizing the question window.",
                fontSize = 13.sp, color = NtaColors.Text
            )

            InstructionHeading("Navigating to a Question:")
            Text(
                "5. Click on the question number in the Question Palette to go to that numbered question directly. Note that using this option does NOT save your answer to the current question.",
                fontSize = 13.sp, color = NtaColors.Text
            )
            Text(
                "6. Click on Save & Next to save your answer for the current question and then go to the next question. Click on Save & Mark for Review to save your answer, mark it for review, and move to the next question.",
                fontSize = 13.sp, color = NtaColors.Text
            )

            InstructionHeading("Answering a Question:")
            Text("• To select your answer, click on the button of one of the options.", fontSize = 13.sp, color = NtaColors.Text)
            Text("• To deselect your chosen answer, click on the Clear button.", fontSize = 13.sp, color = NtaColors.Text)
            Text("• To save your answer, you MUST click on the Save & Next button.", fontSize = 13.sp, color = NtaColors.Text)

            HorizontalDivider(color = Color(0xFFE0E0E0))
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        accepted = !accepted
                        if (accepted) showWarn = false
                    }
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = {
                        accepted = it
                        if (it) showWarn = false
                    },
                    colors = CheckboxDefaults.colors(checkedColor = NtaColors.Primary)
                )
                Text(
                    text = "I have read and understood the instructions. All computer hardware allotted to me are in proper working condition. I declare that I am not in possession of / not wearing / not carrying any prohibited gadget like mobile phone, bluetooth devices etc. / any prohibited material with me into the Examination Hall.",
                    fontSize = 12.5.sp,
                    color = NtaColors.Text,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            HorizontalDivider(color = Color(0xFFE0E0E0))

            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                NtaButton(
                    text = "PROCEED",
                    variant = NtaButtonVariant.SUCCESS,
                    onClick = {
                        if (!accepted) showWarn = true else onProceed()
                    },
                    large = true,
                    modifier = Modifier.widthIn(min = 240.dp)
                )
            }
        }
    }

    if (showWarn) {
        NtaModalDialog(
            message = CbtModalMessage(
                title = "Instructions",
                body = "Please accept the terms and conditions before proceeding."
            ),
            onDismiss = { showWarn = false }
        )
    }
}

@Composable
private fun InstructionHeading(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = NtaColors.Text,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
private fun LegendRow(icon: androidx.compose.ui.graphics.ImageBitmap?, description: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (icon != null) {
            Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(width = 30.dp, height = 25.dp))
        }
        Text(description, fontSize = 12.5.sp, color = NtaColors.Text)
    }
}
