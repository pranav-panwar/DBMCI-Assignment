package com.example.dbmciassignment.data

import android.content.Context
import android.content.SharedPreferences

class QuizPreference(context: Context) {
    private val pref: SharedPreferences = context.getSharedPreferences("quiz_prefs", Context.MODE_PRIVATE)

    fun saveProgress(moduleId: String, score: Int,totalQuestions:Int) {
        pref.edit().apply{
            putBoolean(moduleId,true)
            putInt("score_$moduleId",score)
            putInt("questions_$moduleId",totalQuestions)
        }.apply()
    }

    fun isCompleted(moduleId: String): Boolean {
        return pref.getBoolean(moduleId, false)
    }

    fun getScore(moduleId: String): Int {
        return pref.getInt("score_$moduleId", 0)
    }

    fun getTotalQuestions(moduleId:String): Int{
        return pref.getInt("questions_$moduleId", 0)
    }


}