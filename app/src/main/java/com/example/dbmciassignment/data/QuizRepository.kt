package com.example.dbmciassignment.data

import android.content.Context
import com.example.dbmciassignment.model.Question
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface QuizApiService {
    @GET("dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw")
    suspend fun getQuestions(): List<Question>
}

class QuizRepository(private val context: Context) {

    private val apiService: QuizApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://gist.githubusercontent.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuizApiService::class.java)
    }

    suspend fun getQuestions(): List<Question> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getQuestions()
            validateQuestions(response)
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to local asset
            loadFromAssets()
        }
    }

    private fun loadFromAssets(): List<Question> {
        return try {
            val jsonString = context.assets.open("questions.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<Question>>() {}.type
            val rawQuestions: List<Question> = Gson().fromJson(jsonString, listType)
            validateQuestions(rawQuestions)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun validateQuestions(rawList: List<Question>?): List<Question> {
        if (rawList == null) return emptyList()
        val validated = mutableListOf<Question>()
        for (q in rawList) {
            // Safeguard against Gson setting non-nullable Kotlin fields to null via reflection
            val questionText = q.question ?: ""
            val optionsList = q.options ?: emptyList()
            val correctIndex = q.correctOptionIndex

            if (questionText.isNotEmpty() && optionsList.size >= 2 && correctIndex in 0 until optionsList.size) {
                validated.add(
                    Question(
                        id = q.id,
                        question = questionText,
                        options = optionsList,
                        correctOptionIndex = correctIndex
                    )
                )
            }
        }
        return validated
    }
}
