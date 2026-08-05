package com.example.dbmciassignment

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.dbmciassignment.data.QuizPreference
import com.example.dbmciassignment.data.QuizRepository
import com.example.dbmciassignment.ui.QuizApp
import com.example.dbmciassignment.ui.theme.DBMCIAssignmentTheme
import com.example.dbmciassignment.viewmodel.QuizViewModel
import com.example.dbmciassignment.viewmodel.QuizViewModelFactory

class MainActivity : ComponentActivity() {

    private val repository by lazy { QuizRepository(applicationContext) }
    private val quizPref by lazy { QuizPreference(applicationContext) }
    private val viewModelFactory by lazy { QuizViewModelFactory(repository, quizPref) }
    private val viewModel: QuizViewModel by viewModels { viewModelFactory }

    private var backPressedTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        // Back press: on home screen (SUBJECTS) double-tap to exit, on other screens go back to home
        val backPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val currentScreen = viewModel.uiState.value.screen

                if (currentScreen == com.example.dbmciassignment.viewmodel.Screen.SUBJECTS) {
                    // Home screen: double-tap to exit
                    if (backPressedTime + 2000 > System.currentTimeMillis()) {
                        finish()
                    } else {
                        Toast.makeText(
                            applicationContext,
                            getString(R.string.toast_back_press),
                            Toast.LENGTH_SHORT
                        ).show()
                        backPressedTime = System.currentTimeMillis()
                    }
                } else {
                    // Quiz or Results screen: go back to home
                    viewModel.goBack()
                }
            }
        }
        onBackPressedDispatcher.addCallback(this, backPressedCallback)

        setContent {
            // Force Light Theme (White and Orange)
            DBMCIAssignmentTheme(darkTheme = false) {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    QuizApp(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}