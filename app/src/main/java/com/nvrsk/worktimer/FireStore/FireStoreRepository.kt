package com.nvrsk.worktimer.firestore

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObjects
import com.nvrsk.worktimer.utils.WorkSheet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.DayOfWeek
import java.time.LocalDate


data class TimePeriodForFirestore(
    val start: Timestamp = Timestamp.now(),
    val end: Timestamp = Timestamp.now(),
)

data class WorkSheetForFirestore(
    val startDate: Timestamp? = null,
    val workPeriods: List<TimePeriodForFirestore> = emptyList(),
    val breakPeriods: List<TimePeriodForFirestore> = emptyList(),
    val sheetTitle: String = "untitled",
)

class FirestoreRepository(uid: String) {

    private val db = Firebase.firestore
    private val ref = db.collection("users").document(uid).collection("worksheets")

    private val _workSheets = MutableStateFlow(emptyList<WorkSheet>())
    val workSheets = _workSheets.asStateFlow()

    private val _loadedDays = MutableStateFlow(emptyList<LocalDate>())
    val loadedDays = _loadedDays.asStateFlow()

    fun addWorkSheet(sheet: WorkSheet) {
        ref.add(sheet.toFirestoreFormat()).addOnSuccessListener { documentReference ->
            Log.d("Firestore", "DocumentSnapshot written with ID: ${documentReference.id}")
        }.addOnFailureListener { e ->
            Log.w("Firestore", "Error adding document", e)
        }
    }

    private fun getFirstWorkSheets() {
        val thisMonday = LocalDate.now().with(DayOfWeek.MONDAY)
        val start = thisMonday.plusWeeks(-4)
        val end = thisMonday.plusWeeks(5)

        ref.whereGreaterThanOrEqualTo("startDate", start.toFirebaseTimestamp())
            .whereLessThan("startDate", end.toFirebaseTimestamp())
            .get()
            .addOnSuccessListener { documents ->
                _workSheets.value = documents.toObjects<WorkSheetForFirestore>()
                    .map { it.toWorkSheet() }
                    .sortedBy { it.getStartDate() }
                    .distinct()
                _loadedDays.value = buildDaysList(start, end)
                Log.d("Firestore", "Loaded ${documents.size()} worksheets")
                Log.d("Firestore", "Loaded days: ${_loadedDays.value.size}")
            }
            .addOnFailureListener { e ->
                Log.w("Firestore", "Error getting documents", e)
            }
    }

    fun loadWorkSheets(startDate: LocalDate, endDate: LocalDate) {
        require(!endDate.isBefore(startDate)) { "End date can't be before start date" }
        ref.whereGreaterThanOrEqualTo("startDate", startDate.toFirebaseTimestamp())
            .whereLessThan("startDate", endDate.plusDays(1).toFirebaseTimestamp())
            .get()
            .addOnSuccessListener { documents ->
                _workSheets.value = (_workSheets.value + documents.toObjects<WorkSheetForFirestore>()
                    .map { it.toWorkSheet() })
                    .sortedBy { it.getStartDate() }
                    .distinct()
                _loadedDays.value += buildDaysList(startDate, endDate.plusDays(1)).sorted()
                Log.d("Firestore", "Loaded ${documents.size()} worksheets")
                Log.d("Firestore", "Loaded days: ${_loadedDays.value.size}")
            }
            .addOnFailureListener { e ->
                Log.w("Firestore", "Error getting documents", e)
            }
    }

    init {
        getFirstWorkSheets()
    }

}