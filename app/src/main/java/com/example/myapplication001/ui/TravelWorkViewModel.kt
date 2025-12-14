package com.example.myapplication001.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.example.myapplication001.data.TravelWorkRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class TravelWorkViewModel(private val repository: TravelWorkRepository) : ViewModel() {

    val workInfo: StateFlow<WorkInfo?> = repository.outputWorkInfo
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun scheduleWork() {
        repository.scheduleDailyReminder()
    }

    fun cancelWork() {
        repository.cancelWork()
    }
}

class TravelWorkViewModelFactory(private val repository: TravelWorkRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TravelWorkViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TravelWorkViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
