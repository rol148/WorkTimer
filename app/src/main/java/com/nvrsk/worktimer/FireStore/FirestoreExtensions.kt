package com.nvrsk.worktimer.firestore

import com.google.firebase.Timestamp
import com.nvrsk.worktimer.utils.TimePeriod
import com.nvrsk.worktimer.utils.WorkSheet
import java.time.LocalDateTime
import java.time.ZoneId

fun LocalDateTime.toFirebaseTimestamp(): Timestamp {
    val instant = this.atZone(ZoneId.systemDefault()).toInstant()
    return Timestamp(instant)
}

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
