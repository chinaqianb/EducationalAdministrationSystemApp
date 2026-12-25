package com.example.educationaladministrationsystem.width.helpPage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.educationaladministrationsystem.processLogic.help.HelpMdFilePageViewModel
import com.mikepenz.markdown.m3.Markdown

class HelpMdFilePage {
    @Composable
    fun InitMdPage(id: Int, paddingValues: PaddingValues){
        val context= LocalContext.current
        val viewModel: HelpMdFilePageViewModel= viewModel(
            factory = remember(id){
                viewModelFactory {
                    initializer { HelpMdFilePageViewModel(createSavedStateHandle(),context) }
                }
            }
        )
        val loading by viewModel.loading.collectAsState()
        val mdData by viewModel.mdData.collectAsState()

        if (loading){
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(30.dp))//转圈动画
            }
        }else{
            Column(Modifier.padding(paddingValues).fillMaxSize().padding(10.dp).background(Color(0xFFF6F6F6))
                .verticalScroll(rememberScrollState()),

            ){
                MdFile(mdData)
            }

        }
    }
    @Composable
    private fun MdFile(mdString: String){
        Markdown(mdString)

    }
}