package com.nvrsk.worktimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nvrsk.worktimer.application.WorkTimerApp
import com.nvrsk.worktimer.auth.AuthViewModel
import com.nvrsk.worktimer.screens.MainScreen
import com.nvrsk.worktimer.ui.theme.WorkTimerTheme


class MainActivity : ComponentActivity() {

    // Старый вариант через object и дженерики — для понимания механики
    // private val authViewModel: AuthViewModel by viewModels {
    //     object : ViewModelProvider.Factory {
    //         override fun <T : ViewModel> create(modelClass: Class<T>): T {
    //             @Suppress("UNCHECKED_CAST")
    //             return AuthViewModel(
    //                 (application as WorkTimerApp).authRepository
    //             ) as T
    //         }
    //     }
    // }

    private val authViewModel: AuthViewModel by viewModels {
        viewModelFactory {
            initializer {
                AuthViewModel((application as WorkTimerApp).authRepository)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        enableEdgeToEdge()
        setContent {
            WorkTimerTheme {

                MainScreen(authViewModel)
            }
        }
    }
}

