package com.example.educationaladministrationsystem.width.helpPage

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.educationaladministrationsystem.R
import com.example.educationaladministrationsystem.processLogic.aboutUs.JoinQQGroup
import com.example.educationaladministrationsystem.width.settings.Settings
import com.composables.icons.lucide.R.drawable as Lucide

class HelpPage {
    @Composable
    fun InitHelpPage(paddingValues: PaddingValues,onclick: ( Int) -> Unit){
        var showDialog by remember { mutableStateOf(false) }
        val context= LocalContext.current
        Column(Modifier.padding(paddingValues).fillMaxSize().background(Color(0xFFF6F6F6))
        ){
            HelpPageList( {id-> onclick(id) },{showDialog=true})
            if (showDialog){
                JoinUsDialog(context,{showDialog=false})
            }
        }

    }
    data class MdFileItem(val name: String,val id: Int)
    @Composable
    private fun HelpPageList(onclick: ( Int) -> Unit,showDialog:()-> Unit){
        val mdList=listOf(MdFileItem("无法自动登录教务系统",R.raw.eas_login_help),
            MdFileItem("无法打开我的课表或加载错误",R.raw.class_table_open),
            MdFileItem("如何打开提醒功能",R.raw.class_table_notice_open),
            MdFileItem("提醒功能不提醒或失效",R.raw.class_table_notice_no_notice),
            MdFileItem("如何更改个人头像和昵称",R.raw.my_page_change_image))
        Settings().RenderSettingBoxItem("帮助", content = {
            LazyColumn(modifier = Modifier.fillMaxSize()){
               items(mdList){
                   HelpPageListItem(it){ i -> onclick(i)}
                   HorizontalDivider(thickness = 0.5.dp,color= MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                   if (it==mdList.last()){
                       Spacer(modifier = Modifier.height(10.dp))
                       Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()){
                           Text("交流与反馈bug~", color = Color(0xCC5C4574), modifier = Modifier.clickable {
                               showDialog()
                           }, textAlign = TextAlign.Center)

                       }
                   }

               }
            }
        })
    }
    @Composable
    private fun HelpPageListItem(item: MdFileItem, onclick:( Int)-> Unit){
        ListItem(
            headlineContent = { Text( item.name)},
            trailingContent = {Icon(imageVector = ImageVector.vectorResource(Lucide.lucide_ic_chevron_right), contentDescription = "进入")},//尾随元素
            modifier = Modifier.clickable { onclick(item.id) }//可点击
        )
    }
    @Composable
    private fun JoinUsDialog(context: Context,onClose:()-> Unit){
        AlertDialog(
            onDismissRequest = {onClose()},
            title = {Text("交流与反馈~")},
            text = {Text("qq群号:1106570018")},
            confirmButton = {TextButton(onClick = { JoinQQGroup.addGroup(context);onClose()}){Text("加群")} },
            dismissButton = { TextButton(onClick = {onClose()}){Text("取消")}}
        )
    }

}