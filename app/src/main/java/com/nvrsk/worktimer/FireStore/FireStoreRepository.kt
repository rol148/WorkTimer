package com.nvrsk.worktimer.firestore

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.firestore
import com.nvrsk.worktimer.utils.WorkSheet

data class TimePeriodForFirestore(
    val start: Timestamp = Timestamp.now(),
    val end: Timestamp = Timestamp.now(),
)

data class WorkSheetForFirestore(
    val startDate: Timestamp? = null,
    val workPeriods: List<TimePeriodForFirestore> = emptyList(),
    val breakPeriods: List<TimePeriodForFirestore> = emptyList(),
    val sheetTitle: String? = null,
)

class FirestoreRepository(uid: String) {

    private val db = Firebase.firestore
    private val ref = db.collection("users").document(uid).collection("worksheets")

    fun addWorkSheet(sheet: WorkSheet) {
        ref.add(sheet.toFirestoreFormat()).addOnSuccessListener { documentReference ->
            Log.d("Firestore", "DocumentSnapshot written with ID: ${documentReference.id}")
        }.addOnFailureListener { e ->
            Log.w("Firestore", "Error adding document", e)
        }
    }
}