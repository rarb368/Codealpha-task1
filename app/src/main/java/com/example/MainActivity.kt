package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ScienceStudyApp
import com.example.ui.viewmodel.ScienceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ScienceViewModel = viewModel(
                factory = ScienceViewModel.provideFactory(application)
            )
            ScienceStudyApp(viewModel = viewModel)
        }
    }
}
