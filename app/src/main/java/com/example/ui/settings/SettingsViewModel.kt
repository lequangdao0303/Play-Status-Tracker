package com.example.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: AppRepository) : ViewModel() {

    private val _pollingInterval = MutableStateFlow(10) // 10 minutes default
    val pollingInterval = _pollingInterval.asStateFlow()

    private val _useProxy = MutableStateFlow(false)
    val useProxy = _useProxy.asStateFlow()

    private val _activeKeysCount = MutableStateFlow(2) // Mock showing 2 credentials active
    val activeKeysCount = _activeKeysCount.asStateFlow()

    private val _slackTemplate = MutableStateFlow("🚀 App {app_name} ({version}) đã chính thức LIVE trên Google Play! Link: {store_url}")
    val slackTemplate = _slackTemplate.asStateFlow()

    private val _telegramTemplate = MutableStateFlow("🔔 App Tracker: {app_name} ({package_name}) đổi trạng thái sang: {status}. Phiên bản {version}!")
    val telegramTemplate = _telegramTemplate.asStateFlow()

    fun updatePollingInterval(interval: Int) {
        _pollingInterval.value = interval
    }

    fun setUseProxy(enabled: Boolean) {
        _useProxy.value = enabled
    }

    fun updateSlackTemplate(template: String) {
        _slackTemplate.value = template
    }

    fun updateTelegramTemplate(template: String) {
        _telegramTemplate.value = template
    }
}
