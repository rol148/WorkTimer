package com.nvrsk.worktimer.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nvrsk.worktimer.auth.AuthViewModel

@Composable
fun MainScreen(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val currentRoute = currentRoute(navController)
    val uiState by authViewModel.uiState.collectAsState()

    when {
        // 1. Первый запуск — ждём ответа Firebase
        uiState.isInitializing -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        // 2. Инициализация завершена — показываем навигацию
        else -> {
            val startDestination = if (uiState.isSignedIn) Screen.Timer.route else Screen.SignIn.route
            Scaffold(
                topBar = { if ((currentRoute != Screen.Timer.route) && (currentRoute != Screen.SignIn.route)) MyTopAppBar(currentRoute, navController) }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(Screen.Timer.route) { TimerScreenRoute(navController = navController, firestoreRepo = authViewModel.firestoreRepository!!) }
                    composable(Screen.WorkSheetView.route) { WorkSheetViewRoute() }
                    composable(Screen.WeeklyCalendar.route) { WeeklyCalendarRoute(authViewModel.firestoreRepository!!) }
                    composable(Screen.SignIn.route) { SignInRoute(authViewModel) }
                    composable(Screen.Settings.route) { SettingsRoute(authViewModel) }
                }

                // 3. Поверх экрана входа — спиннер когда идёт процесс signIn
                if (uiState.isSigningIn) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTopAppBar(currentRoute: String?, navController: NavHostController) {
    val title = Screen.getTitleByRoute(currentRoute)
    TopAppBar(
        title = { Text(text = title) },
        navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        }
    )
}

@Composable
fun currentRoute(navController: NavHostController): String? {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}


