package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.database.StudyDatabase
import com.example.data.repository.StudyRepository
import com.example.ui.screens.StudyMasterAppMain
import com.example.ui.theme.StudyMasterTheme
import com.example.ui.viewmodel.StudyViewModel
import com.example.ui.viewmodel.StudyViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize local SQLite Room Database instance
        val database = StudyDatabase.getDatabase(applicationContext)

        // 2. Wire up the Abstract Repository
        val repository = StudyRepository(database.studyDao())

        // 3. Instantiate viewmodel via custom Factory
        val factory = StudyViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, factory)[StudyViewModel::class.java]

        setContent {
            StudyMasterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    StudyMasterAppMain(viewModel)
                }
            }
        }
    }
}
