package com.example.educationaladministrationsystem.processLogic.classTable.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.educationaladministrationsystem.width.widget.ClassTableWidget

class ClassTableWidgetDailyUpdate(appContext: Context,params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        //更新widget
        ClassTableWidget().apply {
            updateAll(applicationContext)
        }
        return Result.success()
    }
}