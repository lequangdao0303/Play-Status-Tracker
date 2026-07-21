package com.example.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AppTimelineEvent
import com.example.domain.model.MonitoredApp
import com.example.domain.repository.AppRepository
import com.example.domain.usecase.GetAppStatusUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppDetailViewModel(
    private val repository: AppRepository,
    private val getAppStatusUseCase: GetAppStatusUseCase
) : ViewModel() {

    private val _packageName = MutableStateFlow("")
    
    val app: StateFlow<MonitoredApp?> = _packageName
        .flatMapLatest { pkg ->
            if (pkg.isBlank()) flowOf(null) else repository.getAppByPackageName(pkg)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val timelineEvents: StateFlow<List<AppTimelineEvent>> = _packageName
        .flatMapLatest { pkg ->
            if (pkg.isBlank()) flowOf(emptyList()) else repository.getTimelineEvents(pkg)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isChecking = MutableStateFlow(false)
    val isChecking = _isChecking.asStateFlow()

    fun setPackageName(pkg: String) {
        _packageName.value = pkg
    }

    fun toggleAutoMonitor(enabled: Boolean) {
        val currentApp = app.value ?: return
        viewModelScope.launch {
            repository.updateApp(currentApp.copy(autoMonitor = enabled))
        }
    }

    fun triggerStatusCheck() {
        val currentApp = app.value ?: return
        viewModelScope.launch {
            _isChecking.value = true
            try {
                getAppStatusUseCase(currentApp.packageName)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isChecking.value = false
            }
        }
    }
}
