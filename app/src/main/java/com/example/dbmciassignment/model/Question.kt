package com.example.dbmciassignment.model

data class Question(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int
)


data class Subjects(val id :String,
                    val title:String,
                    val description:String,
                    val questions_url:String)