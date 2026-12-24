package com.memoneet.qbank.ui.screens.cbt

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Premium thick draggable scrollbar overlay for Solutions LazyColumn.
 * - Hidden when idle; smoothly fades in on scroll or direct thumb grab.
 * - Hold and drag the thick pill thumb to scrub proportionally across all items.
 * - Displays a live floating range chip (e.g. "Q1–Q3") to the left of the thumb with a status dot.
 */
@Composable
fun FastRangeScrollbar(
    listState: LazyListState,
    itemCount: Int,
    labelForIndex: (Int) -> String,
    accentColorForIndex: (Int) -> Color,
    modifier: Modifier = Modifier
) {
    if (itemCount <= 1) return

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var isVisible by remember { mutableStateOf(false) }

    val isScrolling by remember { derivedStateOf { listState.isScrollInProgress } }

    LaunchedEffect(isScrolling, isDragging) {
        if (isScrolling || isDragging) {
            isVisible = true
        } else {
            delay(1300L)
            isVisible = false
        }
    }

    val scrollFraction by remember(itemCount) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val total = layoutInfo.totalItemsCount
            val visibleItems = layoutInfo.visibleItemsInfo
            if (total <= 1 || visibleItems.isEmpty()) return@derivedStateOf 0f
            val first = listState.firstVisibleItemIndex.toFloat()
            val lastVisible = visibleItems.last().index
            if (lastVisible >= total - 1) return@derivedStateOf 1f
            val maxScrollable = (total - visibleItems.size).coerceAtLeast(1)
            (first / maxScrollable.toFloat()).coerceIn(0f, 1f)
        }
    }

    val rangeInfo by remember(itemCount) {
        derivedStateOf {
            val visible = listState.layoutInfo.visibleItemsInfo
            if (visible.isEmpty()) return@derivedStateOf Triple("Q1", Color(0xFF2563EB), 0)
            val firstIdx = visible.first().index.coerceIn(0, itemCount - 1)
            val lastIdx = visible.last().index.coerceIn(0, itemCount - 1)
            val firstLbl = labelForIndex(firstIdx)
            val lastLbl = labelForIndex(lastIdx)
            val rangeText = if (firstLbl == lastLbl) firstLbl else "$firstLbl–$lastLbl"
            Triple(rangeText, accentColorForIndex(firstIdx), firstIdx)
        }
    }

    val activeFraction = if (isDragging) dragFraction else scrollFraction

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .width(128.dp)
            .padding(end = 3.dp, top = 8.dp, bottom = 8.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        val trackHeightPx = with(density) { maxHeight.toPx() }
        val thumbHeightDp = 64.dp
        val thumbHeightPx = with(density) { thumbHeightDp.toPx() }
        val maxOffsetPx = (trackHeightPx - thumbHeightPx).coerceAtLeast(1f)
        val thumbTopPx = (activeFraction * maxOffsetPx).roundToInt()

        // Always-present invisible right-edge grab strip so users can hold & scrub anytime
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(30.dp)
                .pointerInput(itemCount, maxOffsetPx) {
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            val f = ((offset.y - thumbHeightPx / 2f) / maxOffsetPx).coerceIn(0f, 1f)
                            dragFraction = f
                            val targetIdx = (f * (itemCount - 1)).roundToInt().coerceIn(0, itemCount - 1)
                            scope.launch { listState.scrollToItem(targetIdx) }
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            val f = ((change.position.y - thumbHeightPx / 2f) / maxOffsetPx).coerceIn(0f, 1f)
                            dragFraction = f
                            val targetIdx = (f * (itemCount - 1)).roundToInt().coerceIn(0, itemCount - 1)
                            scope.launch { listState.scrollToItem(targetIdx) }
                        }
                    )
                }
        )

        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn() + slideInHorizontally { it / 2 },
            exit = fadeOut() + slideOutHorizontally { it / 2 },
            modifier = Modifier.fillMaxHeight()
        ) {
            Box(modifier = Modifier.fillMaxHeight()) {
                // Subtle vertical track rail
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp)
                        .fillMaxHeight()
                        .width(6.dp)
                        .background(
                            color = Color(0xFF0F172A).copy(alpha = 0.08f),
                            shape = RoundedCornerShape(6.dp)
                        )
                )

                // Floating thumb + live Q-range pill immediately to the LEFT of the thumb
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset { IntOffset(0, thumbTopPx) }
                        .height(thumbHeightDp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Live Q1–Q3 floating chip
                    Surface(
                        color = Color(0xFF0F172A).copy(alpha = 0.94f),
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 8.dp,
                        modifier = Modifier.border(
                            width = 1.dp,
                            color = rangeInfo.second.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(rangeInfo.second, CircleShape)
                            )
                            Text(
                                text = rangeInfo.first,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    // Thick tactile draggable thumb
                    Box(
                        modifier = Modifier
                            .width(if (isDragging) 14.dp else 11.dp)
                            .height(thumbHeightDp)
                            .shadow(6.dp, RoundedCornerShape(10.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        if (isDragging) Color(0xFF2563EB) else Color(0xFF1E3A8A),
                                        if (isDragging) Color(0xFF4F46E5) else Color(0xFF2563EB)
                                    )
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = 1.5.dp,
                                color = Color.White.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .pointerInput(itemCount, maxOffsetPx) {
                                detectDragGestures(
                                    onDragStart = {
                                        isDragging = true
                                        dragFraction = scrollFraction
                                    },
                                    onDragEnd = { isDragging = false },
                                    onDragCancel = { isDragging = false },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val next = (dragFraction + dragAmount.y / maxOffsetPx).coerceIn(0f, 1f)
                                        dragFraction = next
                                        val targetIdx = (next * (itemCount - 1)).roundToInt().coerceIn(0, itemCount - 1)
                                        scope.launch { listState.scrollToItem(targetIdx) }
                                    }
                                )
                            }
                    )
                }
            }
        }
    }
}
