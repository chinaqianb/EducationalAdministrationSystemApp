package com.example.educationaladministrationsystem.width.widget

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.educationaladministrationsystem.processLogic.classTable.widget.EveryDayClassTable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.format.DateTimeFormatter

class ClassTableWidget: GlanceAppWidget() {
    data class ClassTableEveryData(val className: String,val classPlace: String,val classTime: String)
    private val color=listOf(
        Color(0xEEF4EADB),
        Color(0xEEE4E5F2),
        Color(0xEEDDE5F2)
    )
    private val testData=listOf<ClassTableEveryData>(
        ClassTableEveryData("高等数学","主教学楼101","8:10-9:50"),
        ClassTableEveryData("线性代数","主教学楼105","10:10-11:50"),
        ClassTableEveryData("C语言程序设计","信息楼404","14:00-15:40"),
        ClassTableEveryData("Java程序设计","信息楼502","16:00-17:40"),
        ClassTableEveryData("汇编语言程序设计","信息楼303","18:40-20:20")
    )
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data= try {
            EveryDayClassTable.addWidgetUpdateWorker(context)//注册每日更新widget
            withContext(Dispatchers.IO) {
                EveryDayClassTable.getEveryDayClassList(context)
            }

        }catch (e:Exception){
            Log.d("ClassTableWidget","${e.message}")
            Pair(null,null)
        }
        provideContent {
                RenderWidget(data.first,data.second)
        }
    }

//    override suspend fun providePreview(context: Context, widgetCategory: Int) {
//        provideContent {
//            RenderWidget(list)
//        }
//    }
    @Composable
    private fun RenderWidget(list: List<ClassTableEveryData>?,weekClass: EveryDayClassTable.EveryWeekClass?){
        Scaffold(modifier = GlanceModifier.fillMaxSize().background(Color(0xFFF1F1F1)), titleBar =
            {RenderTitleBar(weekClass)},content ={
            if (list==null){
                RenderLoadingErr()
            }else if (list.isEmpty()){
                RenderTodayNoClass()
            }
            else{
            LazyColumn() {
                items(list.size) { index ->
                    androidx.glance.layout.Column {
                        RenderClassIndex(list[index], color[(index + 1) % color.size])
                        if (index != list.size - 1) {
                            androidx.glance.layout.Spacer(GlanceModifier.height(4.dp))
                        }
                    }
                }

            }
            }
        })
    }
    @Composable
    private fun RenderTodayNoClass(){
        Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = androidx.glance.layout.Alignment.Center) {
            Text("今日无课")
        }
    }
    @Composable
    private fun RenderLoadingErr(){
        Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = androidx.glance.layout.Alignment.Center) {
            Text("加载错误")
        }
    }
    @Composable
    private fun RenderTitleBar(week: EveryDayClassTable.EveryWeekClass?){
        if (week!=null) {
            androidx.glance.layout.Row(modifier = GlanceModifier.padding(5.dp).fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalAlignment = androidx.glance.layout.Alignment.Horizontal.CenterHorizontally,
                verticalAlignment = androidx.glance.layout.Alignment.CenterVertically) {
                androidx.glance.layout.Row {
                    Text(
                        week.date.format(DateTimeFormatter.ofPattern("MM/dd")), style = TextStyle(
                            fontSize = 20.sp
                        )
                    )
                    Text(
                        week.weekName, style = TextStyle(
                            fontSize = 9.sp,
                            color = ColorProvider(Color(0xFF689CF1),Color(0xFF689CF1) )
                        )
                    )
                }
                androidx.glance.layout.Spacer(modifier = GlanceModifier.defaultWeight())
                Text("${week.weekNum}周", style = TextStyle(
                    fontSize = 12.sp
                ))

            }
        }else{
            androidx.glance.layout.Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text("日期获取失败")
            }
        }
    }
    @Composable
    private fun RenderClassIndex(one: ClassTableEveryData,indexColor: Color){
        androidx.glance.layout.Row(modifier = ClassIndexModifier(indexColor)){
            androidx.glance.layout.Column{
                Text(one.className, maxLines = 1, modifier = GlanceModifier.defaultWeight(), style =
                    TextStyle(fontSize = 14.sp))
                Text("${one.classTime} | ${one.classPlace}", style =
                    TextStyle(color = androidx.glance.color.ColorProvider(Color.Gray,Color.White),
                        fontSize = 10.sp))
            }
//            androidx.glance.layout.Spacer(GlanceModifier.defaultWeight())
//            Text(one.classPlace, maxLines = 1, modifier = GlanceModifier.defaultWeight())
//            Text(one.classTime, maxLines = 1, modifier = GlanceModifier.defaultWeight())
        }
    }
    @Composable
    private fun ClassIndexModifier(color: Color): GlanceModifier{
        return GlanceModifier
            .fillMaxWidth()
            .cornerRadius(10.dp)
            .background(color)
            .padding(5.dp)
    }
}