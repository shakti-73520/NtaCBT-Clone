package com.memoneet.qbank.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.MemoNeetApp
import com.memoneet.qbank.data.local.AppStateDatabase.SavedCbtSessionSummary
import com.memoneet.qbank.ui.components.DecorativeScreenBackground
import com.memoneet.qbank.ui.theme.MemoColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CbtHistoryScreen(
    onBack: () -> Unit,
    onOpenSession: (SavedCbtSessionSummary) -> Unit
) {
    val app = LocalContext.current.applicationContext as MemoNeetApp
    val sessions = remember { app.appStateDb.getCompletedCbtSessions() }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Box(modifier = Modifier.fillMaxSize().background(MemoColors.LavenderBg)) {
        DecorativeScreenBackground()
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MemoColors.CardWhite)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MemoColors.TextPrimary)
                    }
                    Box(
                        modifier = Modifier.size(36.dp).background(MemoColors.TintBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Computer, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Solved CBT History", color = MemoColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${sessions.size} completed test(s)", color = MemoColors.TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        ) { innerPadding ->
            if (sessions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No solved CBT tests yet.", color = MemoColors.TextSecondary, fontSize = 15.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sessions, key = { it.sessionId }) { s ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = MemoColors.ShadowTint)
                                .clickable { onOpenSession(s) },
                            shape = RoundedCornerShape(18.dp),
                            color = MemoColors.CardWhite
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(s.title, color = MemoColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Surface(shape = RoundedCornerShape(14.dp), color = MemoColors.TintBlue) {
                                        Text(
                                            text = "${s.score} / ${s.maxScore}",
                                            color = MemoColors.PrimaryBlue,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Total: ${s.totalQuestions} Q  •  Correct: ${s.correctCount}  •  Wrong: ${s.wrongCount}  •  Skipped: ${s.skippedCount}",
                                    color = MemoColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = dateFmt.format(Date(s.completedAt)),
                                    color = MemoColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
