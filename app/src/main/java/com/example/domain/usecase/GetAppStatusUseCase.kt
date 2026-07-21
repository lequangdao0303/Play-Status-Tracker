package com.example.domain.usecase

import com.example.domain.model.MonitoredApp
import com.example.domain.repository.AppRepository

class GetAppStatusUseCase(private val repository: AppRepository) {
    suspend operator fun invoke(packageName: String): MonitoredApp {
        return repository.refreshAppStatus(packageName)
    }
}
