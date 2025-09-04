package com.nvrsk.worktimer.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nvrsk.worktimer.utils.TimePeriod
import com.nvrsk.worktimer.utils.WorkSheet

@Composable
fun WorkSheetViewScreen(/*workSheet: WorkSheet*/) {
    val items = /*workSheet.getPeriods()*/ List(10) { TimePeriod() }



    LazyColumn(
        Modifier.Companion
            .padding(16.dp)
            .fillMaxSize()
    ) {
        items(items.size) { index ->
            val item = items[index]
            if (index % 2 == 0) ItemView(item, true) else ItemView(item, false)
        }
    }
}

@Composable
fun ItemView(item: TimePeriod, primary: Boolean = true) {
    Card(
        Modifier.Companion.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (primary) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(Modifier.Companion.padding(8.dp)) {
            Text(
                text = if (primary) "Период работы" else "Отдых",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.Companion.height(8.dp))
            Text(text = "${item.start} - ${item.end}")
        }
    }
}