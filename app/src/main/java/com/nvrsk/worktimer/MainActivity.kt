package com.nvrsk.worktimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nvrsk.worktimer.ui.theme.WorkTimerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkTimerTheme {
                /*Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TimerScreen(modifier = Modifier.padding(innerPadding))
                }*/
                TimerScreen()
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    WorkTimerTheme {
        Greeting("Android")
    }
}

@Composable
fun TimerScreen(modifier: Modifier = Modifier) {

    val context = LocalContext.current
    val timerViewModel: TimerViewModel = viewModel(factory = TimerViewModelFactory(context))

    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    var workTime by remember { mutableStateOf(LocalTime.of(0, 0, 0)) }
    var workFlag = remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        while (true) {
            val now = LocalTime.now().withNano(0)
           if(currentTime != now){
               currentTime = now
               if (workFlag.value){
                   workTime = workTime.plusSeconds(1)
               }
           }

            delay(200)
        }
    }

    val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    val formatedCurrentTime = currentTime.format(formatter)
    val formatedWorkTime = workTime.format(formatter)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ToggleCard(formatedCurrentTime, workFlag, timerViewModel)
        Row(
            modifier.wrapContentSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(
                onClick = {}
            ) {
                Icon(painter = painterResource(id = R.drawable.check), contentDescription = "Check")
            }
            Text(
                text = formatedWorkTime,
                style = MaterialTheme.typography.displaySmall
            )
            IconButton(
                onClick = {}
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
fun ToggleCard(currentTime: String, workFlag: MutableState<Boolean>, viewModel: TimerViewModel) {
    var elevated by remember { mutableStateOf(true) }
    var isClickable by remember { mutableStateOf(true) }

    fun onCardClick() {

        elevated = !elevated
        workFlag.value = !workFlag.value
        viewModel.toggleService()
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

