package com.example.dbmciassignment.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dbmciassignment.data.QuizUiState
import com.example.dbmciassignment.model.Subjects

@Composable
fun SubjectsComponent(
    state: QuizUiState,
    onSubjectTap: (Subjects) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(state.subjects, key = { it.subject.id }) { itemState ->
            val subject = itemState.subject
            val isCompleted = itemState.isCompleted

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
                    .clickable { onSubjectTap(subject) },
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Side: Title & Progress
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        if (isCompleted) {
                            Text(
                                text = "${itemState.totalQuestions} Questions | Score: ${itemState.score}/${itemState.totalQuestions}",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        } else {
                            Text(
                                text = "Not Started",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    // Right Side: Action Button
                    Button(
                        onClick = { onSubjectTap(subject) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) Color(0xFFE2E8F0) else Color(0xFFF97316),
                            contentColor = if (isCompleted) Color(0xFF475569) else Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isCompleted) "Review" else "Start",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}