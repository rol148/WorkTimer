package com.nvrsk.worktimer.firestore

import com.google.firebase.Timestamp
import com.nvrsk.worktimer.utils.TimePeriod
import com.nvrsk.worktimer.utils.WorkSheet
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

fun LocalDateTime.toFirebaseTimestamp(): Timestamp {
    val instant = this.atZone(ZoneId.systemDefault()).toInstant()
    return Timestamp(instant)
}

fun LocalDate.toFirebaseTimestamp(): Timestamp =
    atStartOfDay().toFirebaseTimestamp()

fun Timestamp.toLocalDate(): LocalDate =
    Instant.ofEpochSecond(seconds, nanoseconds.toLong())
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

fun Timestamp.toLocalDateTime(): LocalDateTime =
    Instant.ofEpochSecond(seconds, nanoseconds.toLong())
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()

fun TimePeriod.toFirestorePeriod(): TimePeriodForFirestore {
    return TimePeriodForFirestore(
        start = start.toFirebaseTimestamp(),
        end = end.toFirebaseTimestamp()
    )
}

fun WorkSheet.toFirestoreFormat(): WorkSheetForFirestore {
    return WorkSheetForFirestore(
        startDate = this.getStartDate().toFirebaseTimestamp(),
        workPeriods = this.getWorkPeriods().map { it.toFirestorePeriod() },
        breakPeriods = this.getBreakPeriods().map { it.toFirestorePeriod() },
        sheetTitle = this.getSheetTitle()
    )
}

fun WorkSheetForFirestore.toWorkSheet(): WorkSheet {
    val workSheet = WorkSheet()
    this.workPeriods.forEach {
        workSheet.addWorkPeriod(TimePeriod(
            start = it.start.toLocalDateTime(),
            end = it.end.toLocalDateTime()
        ))
    }
    workSheet.setSheetTitle(this.sheetTitle)
    return workSheet
}

fun buildDaysList(start: LocalDate, end: LocalDate): List<LocalDate> {
    val days = mutableListOf<LocalDate>()
    var current = start
    while (current.isBefore(end)) {
        days.add(current)
        current = current.plusDays(1)
    }
    return days
}