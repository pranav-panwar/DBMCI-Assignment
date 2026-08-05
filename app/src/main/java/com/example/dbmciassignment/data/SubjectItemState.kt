package com.example.dbmciassignment.data

import com.example.dbmciassignment.model.Subjects

data class SubjectItemState(
    val subject: Subjects,
    val isCompleted: Boolean,
    val score: Int,
    val totalQuestions: Int
)
