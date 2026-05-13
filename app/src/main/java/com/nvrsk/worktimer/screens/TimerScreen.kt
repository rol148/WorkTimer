package com.nvrsk.worktimer.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.ui.tooling.preview.Preview
import com.nvrsk.worktimer.firestore.FirestoreRepository
import com.nvrsk.worktimer.R
import com.nvrsk.worktimer.application.WorkTimerApp
import com.nvrsk.worktimer.ui.theme.WorkTimerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun TimerScreenRoute(navController: NavHostController, firestoreRepo: FirestoreRepository) {

    val context = LocalContext.current
    val app = context.applicationContext as WorkTimerApp
    val timerRepository = app.timerRepository


    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    val workTime by timerRepository.workTime

    //Time Machine
    LaunchedEffect(Unit) {
        while (true) {
            //Log.d("Service", "isWorking = false")
            val now = LocalTime.now().withNano(0)
            if (currentTime != now) currentTime = now
            delay(80)
        }
    }

    val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    val formattedCurrentTime = currentTime.format(formatter)
    val formattedWorkTime = workTime.format(formatter)


    val isToggled by timerRepository.isServiceActive

    TimerScreen(
        currentTime = formattedCurrentTime,
        workTime = formattedWorkTime,
        isToggled = isToggled,
        onToggle = { timerRepository.toggleService() },
        onConfirmTitle = { workSheetTitle ->
            val workSheet = timerRepository.extractWorkSheet(workSheetTitle)
            firestoreRepo.addWorkSheet(workSheet)
            navController.navigate(Screen.WorkSheetView.route)
        },
        onDestroyWorkSheet = { timerRepository.destroyWorkSheet() },
        onSettingsClick = { navController.navigate(Screen.Settings.route) },
        onCalendarClick = { navController.navigate(Screen.WeeklyCalendar.route) }
    )
}


@Composable
fun TimerScreen(
    currentTime: String,
    workTime: String,
    isToggled: Boolean = false,
    onToggle: () -> Unit = {},
    onConfirmTitle: (String) -> Unit = {},
    onDestroyWorkSheet: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onCalendarClick: () -> Unit = {}
) {
    var openSetNameDialog by remember { mutableStateOf(false) }
    var openDestroyDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val pauseMessage = "Сначала поставьте задачу на паузу"

    when {
        openSetNameDialog -> {
            NameSetDialog(
                onDismiss = { openSetNameDialog = false },
                onConfirm = { workSheetTitle ->
                    onConfirmTitle(workSheetTitle)
                    openSetNameDialog = false
                }
            )
        }

        openDestroyDialog -> {
            DestroyValueDialog(
                onDismiss = { openDestroyDialog = false },
                onConfirm = {
                    onDestroyWorkSheet()
                    openDestroyDialog = false
                }
            )
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Surface(
                    modifier = Modifier.padding(12.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface
                ) {
                    Text(
                        text = data.visuals.message,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ToggleCard(
                    currentTime = currentTime,
                    isToggled = isToggled,
                    onToggle = { onToggle() }
                )
                Row(
                    Modifier.wrapContentSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(
                        onClick = {
                            if (isToggled) {
                                scope.launch { snackbarHostState.showSnackbar(pauseMessage) }
                            } else {
                                openSetNameDialog = true
                            }
                        }
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.check),
                            contentDescription = "Approve"
                        )
                    }
                    Text(
                        text = workTime,
                        style = MaterialTheme.typography.displaySmall
                    )
                    IconButton(
                        onClick = {
                            if (isToggled) {
                                scope.launch { snackbarHostState.showSnackbar(pauseMessage) }
                            } else {
                                openDestroyDialog = true
                            }
                        }
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.delete),
                            contentDescription = "Delete"
                        )
                    }
                }
            }

            IconButton(
                onClick = { onSettingsClick() },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings"
                )
            }

            IconButton(
                onClick = {
                    if (isToggled) {
                        scope.launch { snackbarHostState.showSnackbar(pauseMessage) }
                    } else {
                        onCalendarClick()
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Calendar"
                )
            }

        }
    }
}

@Composable
fun ToggleCard(currentTime: String, isToggled: Boolean, onToggle: () -> Unit) {
    var isClickable by remember { mutableStateOf(true) }

    fun onCardClick() {
        onToggle()
        isClickable = false
    }

    LaunchedEffect(!isClickable) {
        delay(2000)
        isClickable = true
    }

    if (!isToggled) {
        ElevatedCard(
            Modifier
                .wrapContentSize()
                .clickable(enabled = isClickable) { onCardClick() }

        ) {
            Column(
                modifier = Modifier
                    .wrapContentSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = currentTime,
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    } else {
        Card(
            Modifier
                .wrapContentSize()
                .clickable(enabled = isClickable) { onCardClick() }
        ) {
            Column(
                modifier = Modifier
                    .wrapContentSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = currentTime,
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun NameSetDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Назовите задачу") },
        text = {
            TextField(
                value = text,
                onValueChange = { if (it.length <= 30) text = it },
                //colors = TextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surfaceDim),
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(text) }
            ) {
                Text("Готово")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Отмена")
            }
        }
    )
}

@Composable
fun DestroyValueDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Вы уверены?") },
        text = { Text("Время будет сброшено, без возможности восстановления.") },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text("Да")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Нет")
            }
        }
    )
}


@Preview(showBackground = true)
@Composable
fun TimerScreenPreview() {
    WorkTimerTheme {
        TimerScreen(
            currentTime = "12:34:56",
            workTime = "01:23:45",
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NameSetDialogPreview() {
    WorkTimerTheme {
        NameSetDialog(
            onDismiss = {},
            onConfirm = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DestroyValueDialogPreview() {
    WorkTimerTheme {
        DestroyValueDialog(
            onDismiss = {},
            onConfirm = {}
        )
    }
}
