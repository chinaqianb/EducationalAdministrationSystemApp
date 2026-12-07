package com.example.educationaladministrationsystem.processLogic.classTable.widget

import android.content.Context
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.educationaladministrationsystem.processLogic.DataSave
import com.example.educationaladministrationsystem.processLogic.classTable.ClassTableClock
import com.example.educationaladministrationsystem.processLogic.classTable.KbItem
import com.example.educationaladministrationsystem.processLogic.classTable.RqazcItem
import com.example.educationaladministrationsystem.width.widget.ClassTableWidget
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import java.util.concurrent.TimeUnit

object EveryDayClassTable {
    private val dataMap=mapOf("1-2" to "8:10-9:50",
        "3-4" to "10:10-11:50",
        "5-6" to "14:00-15:40",
        "7-8" to "16:00-17:40",
        "9-10" to "18:40-20:20")
    data class EveryWeekClass(val weekName: String,val date: LocalDate,val weekNum: String)
    suspend fun getEveryDayClassList(context: Context): Pair<List<ClassTableWidget.ClassTableEveryData>?, EveryWeekClass?>{
        return matchList(context)
    }
    private suspend fun getNowWeek(context: Context): String{
        val dataSave= DataSave(context)
        val response=dataSave.readClassTermData()
        if (response.isEmpty())return ""
        val nowWeek= ClassTableClock.getNowWeekByList(response)
        return nowWeek
    }
    private suspend fun getTableData(context: Context): Map<String, List<KbItem>> {
        val dataSave= DataSave(context)
        return dataSave.readClassData()
    }
    private suspend fun getWeekData(context: Context): Map<String, List<RqazcItem>> {
        val dataSave= DataSave(context)
        return dataSave.readClassWeekDate()
    }
    private suspend fun matchList(context: Context): Pair<List<ClassTableWidget.ClassTableEveryData>?,EveryWeekClass?>{
        val nowWeek=getNowWeek(context)
        val tableData=getTableData(context)
        val weekData=getWeekData(context)
        if (nowWeek.isEmpty()||tableData.isEmpty()||weekData.isEmpty()){
            Log.d("EveryDayClassTable","week null")
            return Pair(null,null)
        }
        val nowWeekTableData=tableData[nowWeek]?:return Pair(null,null)
        Log.d("EveryDayClassTable","nowWeekTableData not null")
        val now=LocalDate.now()
        val nowDate=now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        val nowWeekDataDate=weekData.values.flatten().firstOrNull { e->e.rq==nowDate }?:return Pair(null,null)
        Log.d("EveryDayClassTable","dataDate null")
        val list=mutableListOf<ClassTableWidget.ClassTableEveryData>()
         for (i in nowWeekTableData){
            if (i.xqj==nowWeekDataDate.xqj.toString()){
                list.add(ClassTableWidget.ClassTableEveryData(i.kcmc?:"",i.cdmc?:"",dataMap[i.jcs]?:"未知时间"))
            }
         }
        val thisWeekData= EveryWeekClass(nowWeekDataDate.xqjmc?:"",now,nowWeek)
        return Pair(list,thisWeekData)
    }
    fun addWidgetUpdateWorker(context: Context){
        val now = Calendar.getInstance()
        val nextMidnight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            // 如果今天已经过了午夜，则从明天的午夜开始算
            if (before(now)) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        val initialDelay = nextMidnight.timeInMillis - now.timeInMillis
        val res= PeriodicWorkRequestBuilder<ClassTableWidgetDailyUpdate>(
            1, TimeUnit.DAYS,15, TimeUnit.MINUTES)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "class_table_widget_update",
            ExistingPeriodicWorkPolicy.UPDATE,
            res
        )
    }

}