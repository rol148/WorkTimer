package com.nvrsk.worktimer

import android.content.Context
import android.os.Environment
import com.nvrsk.worktimer.utils.WorkSheet


class StorageRepository(private val context: Context) {




    /*fun isExternalStorageWritable() {

        if (Environment.getExternalStorageState() != Environment.MEDIA_MOUNTED) {
            throw IllegalStateException("ExternalStorage is not Writable")
        }
    }*/

    fun setWorkSheetFromJson(json: String): WorkSheet {

        return WorkSheet().fromJson(json)
    }


}