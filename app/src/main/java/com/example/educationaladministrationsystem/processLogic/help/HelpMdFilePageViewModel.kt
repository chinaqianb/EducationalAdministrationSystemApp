package com.example.educationaladministrationsystem.processLogic.help

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HelpMdFilePageViewModel(private val savedStateHandle: SavedStateHandle,context: Context) : ViewModel() {
    private val _loading = MutableStateFlow(false)
    val loading=_loading.asStateFlow()
    private val _mdData =MutableStateFlow("")
    val mdData=_mdData.asStateFlow()

    init {
        viewModelScope.launch {
            val id=savedStateHandle["id"]?:-1
            loadMd(context,id)
        }
    }
    private suspend fun loadMd(context: Context,id: Int){
        try {
            _loading.value=true
            val value = withContext(Dispatchers.IO) {
                context.resources.openRawResource(id).bufferedReader().use { it.readText() }
            }
            _loading.value=false
            _mdData.value=value
        }catch (e: Exception){
            _loading.value=false
            Log.d("helpMdFilePageViewModel", "Loading helpMdFilePageViewModel failed with ${e.message}")
        }
    }
}