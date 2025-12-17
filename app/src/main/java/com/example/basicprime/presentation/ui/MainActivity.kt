package com.example.basicprime.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.basicprime.presentation.PrimeNumbeList.PrimeNumberList
import com.example.basicprime.presentation.theme.BasicPrimeTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * The main entry point of the application.
 *
 * This activity is responsible for setting up the main user interface of the app.
 * It uses Jetpack Compose to build the UI and Hilt for dependency injection.
 * The primary content displayed is the [PrimeNumberList] composable, which shows a list of prime numbers.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BasicPrimeTheme {
                PrimeNumberList()
            }
        }
    }
}