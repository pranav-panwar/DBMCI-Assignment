package com.example.dbmciassignment.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dbmciassignment.R
import com.example.dbmciassignment.model.Question
import com.example.dbmciassignment.viewmodel.QuizUiState
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun QuestionComponent(
    state: QuizUiState,
    onOptionSelected: (Int) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentQuestion = state.questions.getOrNull(state.currentIndex) ?: return
    val totalQuestions = state.questions.size

    val coroutineScope = rememberCoroutineScope()
    val dragOffsetX = remember { Animatable(0f) }

    LaunchedEffect(state.currentIndex) {
        dragOffsetX.snapTo(0f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFFDFB)) // Warm Light off-white background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.quiz_title),
                    color = Color(0xFF0F172A), // Dark slate text
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                // Streak flame container
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            color = Color(0xFFFFEAD9), // Deeper warm orange tint
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = Color(0xFFF97316).copy(alpha = 0.3f), // matching border
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.quiz_streak_label),
                        color = Color(0xFFEA580C), // Matching dark orange text
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Row {
                        for (i in 1..4) {
                            val active = state.streak >= i || (i == 4 && state.streak >= 4)
                            FlameIcon(
                                active = active,
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(horizontal = 1.dp)
                            )
                        }
                    }
                }
            }

            // Streak Message Overlay banner below header if active
            AnimatedVisibility(
                visible = state.streak >= 3,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFF97316), Color(0xFFFF8A00))
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.quiz_streak_banner, state.streak),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Progress Indicators
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = stringResource(R.string.quiz_question_progress, state.currentIndex + 1, totalQuestions),
                        color = Color(0xFF64748B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = stringResource(R.string.quiz_completed_percentage, ((state.currentIndex + 1) * 100) / totalQuestions),
                        color = Color(0xFFF97316),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Progress Bar
                val animatedProgress by animateFloatAsState(
                    targetValue = (state.currentIndex + 1).toFloat() / totalQuestions,
                    animationSpec = tween(durationMillis = 300),
                    label = "progressBar"
                )
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFFF97316), // Orange Progress Bar
                    trackColor = Color(0xFFE2E8F0), // Light slate track
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Animated content container for smooth question transitions
            AnimatedContent(
                targetState = state.currentIndex,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally { width -> width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> -width } + fadeOut()
                    } else {
                        slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> width } + fadeOut()
                    }
                },
                label = "questionCardTransition"
            ) { targetIndex ->
                val questionItem = state.questions[targetIndex]
                
                // Question Card (Bouncy horizontal drag)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(dragOffsetX.value.roundToInt(), 0) }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (dragOffsetX.value < -150f) {
                                        // Swipe threshold met (Right to Left): skip/advance question
                                        onSkip()
                                    } else {
                                        // Reset offset back to zero
                                        coroutineScope.launch {
                                            dragOffsetX.animateTo(
                                                0f,
                                                spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessLow
                                                )
                                            )
                                        }
                                    }
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    // Slow down swipe response slightly for better tactile drag feel
                                    coroutineScope.launch {
                                        dragOffsetX.snapTo(dragOffsetX.value + dragAmount * 0.7f)
                                    }
                                }
                            )
                        }
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = Color.Black.copy(alpha = 0.05f)
                        ),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = questionItem.question,
                            color = Color(0xFF0F172A),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 26.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        // Options
                        questionItem.options.forEachIndexed { index, optionText ->
                            OptionItem(
                                index = index,
                                text = optionText,
                                isSelected = state.selectedOptionIndex == index,
                                isCorrectOption = questionItem.correctOptionIndex == index,
                                isAnswered = state.isAnswered,
                                onClick = { onOptionSelected(index) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Skip Button at bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFFF0E5))
                    .border(1.5.dp, Color(0xFFF97316), RoundedCornerShape(16.dp))
                    .clickable { onSkip() }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.quiz_skip_button),
                    color = Color(0xFFF97316),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = stringResource(R.string.quiz_tip_swipe),
                color = Color(0xFF64748B),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }

        // Full Screen Streak Celebration Pop-up (Transparent dark background)
        AnimatedVisibility(
            visible = state.showStreakCelebration,
            enter = fadeIn(animationSpec = tween(300)) + scaleIn(animationSpec = tween(400)),
            exit = fadeOut(animationSpec = tween(200)) + scaleOut(animationSpec = tween(200))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)), // Removed white background, using dark dim overlay
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFF97316), Color(0xFFFB923C))
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = stringResource(R.string.desc_star),
                            tint = Color.White,
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.streak_celebration_title),
                        color = Color.White, // White text for contrast on dark overlay
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.streak_celebration_desc),
                        color = Color(0xFFCBD5E1), // Light slate text for readability
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

@Composable
fun OptionItem(
    index: Int,
    text: String,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    isAnswered: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        !isAnswered -> Color(0xFFFAFAFA)
        isSelected && isCorrectOption -> Color(0xFFD1FAE5)
        isSelected && !isCorrectOption -> Color(0xFFFEE2E2)
        isCorrectOption -> Color(0xFFD1FAE5)
        else -> Color(0xFFFAFAFA).copy(alpha = 0.4f)
    }

    val borderColor = when {
        !isAnswered -> Color(0xFFE2E8F0)
        isSelected && isCorrectOption -> Color(0xFF10B981)
        isSelected && !isCorrectOption -> Color(0xFFEF4444)
        isCorrectOption -> Color(0xFF10B981)
        else -> Color(0xFFF1F5F9)
    }

    val textColor = when {
        !isAnswered -> Color(0xFF0F172A)
        isCorrectOption -> Color(0xFF065F46)
        isSelected && !isCorrectOption -> Color(0xFF991B1B)
        else -> Color(0xFF0F172A).copy(alpha = 0.4f)
    }

    val indexBgColor = when {
        !isAnswered -> Color(0xFFFFF0E5)
        isCorrectOption -> Color(0xFF10B981)
        isSelected && !isCorrectOption -> Color(0xFFEF4444)
        else -> Color(0xFFFFF0E5).copy(alpha = 0.4f)
    }

    val indexSymbol = when (index) {
        0 -> "A"
        1 -> "B"
        2 -> "C"
        3 -> "D"
        else -> ""
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (!isAnswered) 1.dp else 0.dp, RoundedCornerShape(16.dp))
            .background(backgroundColor, RoundedCornerShape(16.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(enabled = !isAnswered) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(indexBgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isAnswered && isCorrectOption) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = stringResource(R.string.desc_correct),
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            } else if (isAnswered && isSelected && !isCorrectOption) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.desc_incorrect),
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = indexSymbol,
                    color = if (isAnswered) Color.White else Color(0xFFF97316),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = text,
            color = textColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun FlameIcon(active: Boolean, modifier: Modifier = Modifier) {
    val color = if (active) Color(0xFFF97316) else Color(0xFFCBD5E1)
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.05f)
            cubicTo(
                size.width * 0.2f, size.height * 0.35f,
                size.width * 0.08f, size.height * 0.6f,
                size.width * 0.08f, size.height * 0.75f
            )
            cubicTo(
                size.width * 0.08f, size.height * 0.95f,
                size.width * 0.92f, size.height * 0.95f,
                size.width * 0.92f, size.height * 0.75f
            )
            cubicTo(
                size.width * 0.92f, size.height * 0.6f,
                size.width * 0.8f, size.height * 0.35f,
                size.width * 0.5f, size.height * 0.05f
            )
            close()
        }
        
        if (active) {
            drawPath(
                path = path,
                color = Color(0xFFEF4444).copy(alpha = 0.3f),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        drawPath(
            path = path,
            color = color
        )

        if (active) {
            val innerPath = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.45f)
                cubicTo(
                    size.width * 0.3f, size.height * 0.6f,
                    size.width * 0.25f, size.height * 0.7f,
                    size.width * 0.25f, size.height * 0.82f
                )
                cubicTo(
                    size.width * 0.25f, size.height * 0.9f,
                    size.width * 0.75f, size.height * 0.9f,
                    size.width * 0.75f, size.height * 0.82f
                )
                cubicTo(
                    size.width * 0.75f, size.height * 0.7f,
                    size.width * 0.7f, size.height * 0.6f,
                    size.width * 0.5f, size.height * 0.45f
                )
                close()
            }
            drawPath(
                path = innerPath,
                color = Color(0xFFFFD700)
            )
        }
    }
}
