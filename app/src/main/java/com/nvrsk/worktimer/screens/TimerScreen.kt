package com.nvrsk.worktimer.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.tooling.preview.Preview
import com.nvrsk.worktimer.R
import com.nvrsk.worktimer.TimerRepository
import com.nvrsk.worktimer.application.WorkTimerApp
import com.nvrsk.worktimer.ui.theme.WorkTimerTheme
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun TimerScreenRoute(navController: NavHostController) {

    val context = LocalContext.current
    val app = context.applicationContext as WorkTimerApp
    val timerRepository = app.dataShareRepository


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


    TimerScreen(
        currentTime = formattedCurrentTime,
        workTime = formattedWorkTime,
        onToggle = { timerRepository.toggleService() },
        onConfirmName = { name ->
            navController.navigate(Screen.WorkSheets.route)
            Log.d("Json", timerRepository.getJsonWorkSheet(name))
        },
        onDestroyWorkSheet = { timerRepository.destroyWorkSheet() }
    )
}


@Composable
fun TimerScreen(
    currentTime: String,
    workTime: String,
    onToggle: () -> Unit,
    onConfirmName: (String) -> Unit,
    onDestroyWorkSheet: () -> Unit
) {
    val openSetNameDialog = remember { mutableStateOf(false) }
    val openDestroyDialog = remember { mutableStateOf(false) }

    when {
        openSetNameDialog.value -> {
            NameSetDialog(
                onDismiss = { openSetNameDialog.value = false },
                onConfirm = { name ->
                    onConfirmName(name)
                    openSetNameDialog.value = false
                }
            )
        }

        openDestroyDialog.value -> {
            DestroyValueDialog(
                onDismiss = { openDestroyDialog.value = false },
                onConfirm = {
                    onDestroyWorkSheet()
                    openDestroyDialog.value = false
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ToggleCard(currentTime, onToggle)
        Row(
            Modifier.wrapContentSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(
                onClick = { openSetNameDialog.value = true }
            ) {
                Icon(painter = painterResource(id = R.drawable.check), contentDescription = "Check")
            }
            Text(
                text = workTime,
                style = MaterialTheme.typography.displaySmall
            )
            IconButton(
                onClick = { openDestroyDialog.value = true }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.delete),
                    contentDescription = "Delete"
                )
            }
        }
    }
}

@Composable
fun ToggleCard(currentTime: String, onToggle: () -> Unit) {
    var elevated by remember { mutableStateOf(true) }
    var isClickable by remember { mutableStateOf(true) }

    fun onCardClick() {
        elevated = !elevated
        onToggle()
        isClickable = false

    }

    LaunchedEffect(!isClickable) {
        delay(2000)
        isClickable = true
    }


    if (elevated) {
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
        text = { Text("Время будет сброшено, без возможности востановления.") },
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
            onToggle = {},
            onConfirmName = {},
            onDestroyWorkSheet = {}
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
