package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.PlayStatusTrackerApp
import com.example.ui.dashboard.DashboardViewModel
import com.example.ui.detail.AppDetailViewModel
import com.example.ui.add.AddAppViewModel
import com.example.ui.settings.SettingsViewModel
import com.example.ui.activity.ActivityLogViewModel

object ViewModelProvider {
    val Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            // Get the application container
            val application = extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PlayStatusTrackerApp
            val repository = application.container.appRepository
            val getAppStatusUseCase = application.container.getAppStatusUseCase

            return when {
                modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                    DashboardViewModel(repository, getAppStatusUseCase) as T
                }
                modelClass.isAssignableFrom(AppDetailViewModel::class.java) -> {
                    AppDetailViewModel(repository, getAppStatusUseCase) as T
                }
                modelClass.isAssignableFrom(AddAppViewModel::class.java) -> {
                    AddAppViewModel(repository) as T
                }
                modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                    SettingsViewModel(repository) as T
                }
                modelClass.isAssignableFrom(ActivityLogViewModel::class.java) -> {
                    ActivityLogViewModel(repository) as T
                }
                else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
