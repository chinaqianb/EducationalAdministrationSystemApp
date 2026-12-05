package com.example.educationaladministrationsystem.processLogic.classTable.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.example.educationaladministrationsystem.width.widget.ClassTableWidget

class ClassTableWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget= ClassTableWidget()
}