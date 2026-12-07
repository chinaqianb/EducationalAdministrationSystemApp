package com.example.educationaladministrationsystem.processLogic

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object EASNotice {
    const val CHANNEL_ID = "eas_classTable_Notice_v2"
    fun createNoticeChannel(context: Context){
        if (Build.VERSION.SDK_INT>= Build.VERSION_CODES.O){
            val import= NotificationManager.IMPORTANCE_DEFAULT
            val channel= NotificationChannel(CHANNEL_ID,"教务系统课表",import)
                .apply {
                    setSound(null, null)//没声音
                    enableVibration(false)//关闭震动
                    lockscreenVisibility= Notification.VISIBILITY_PUBLIC
                }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }


}