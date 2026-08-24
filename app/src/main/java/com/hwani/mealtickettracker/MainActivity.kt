package com.hwani.mealtickettracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hwani.mealtickettracker.data.MealTicketRepository
import com.hwani.mealtickettracker.ui.MealTicketApp
import com.hwani.mealtickettracker.ui.MealTicketViewModel
import com.hwani.mealtickettracker.ui.theme.MealTicketTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = MealTicketRepository(applicationContext)

        setContent {
            MealTicketTheme {
                val trackerViewModel: MealTicketViewModel = viewModel(
                    factory = MealTicketViewModel.Factory(repository),
                )
                MealTicketApp(viewModel = trackerViewModel)
            }
        }
    }
}

