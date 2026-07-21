package com.example.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AppStatus
import com.example.domain.model.AppTimelineEvent
import com.example.domain.model.MonitoredApp
import com.example.domain.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddAppViewModel(private val repository: AppRepository) : ViewModel() {

    private val _friendlyName = MutableStateFlow("")
    val friendlyName = _friendlyName.asStateFlow()

    private val _packageName = MutableStateFlow("")
    val packageName = _packageName.asStateFlow()

    private val _storeRegion = MutableStateFlow("Vietnam (vi_VN)")
    val storeRegion = _storeRegion.asStateFlow()

    private val _telegramEnabled = MutableStateFlow(false)
    val telegramEnabled = _telegramEnabled.asStateFlow()

    private val _telegramBotChatId = MutableStateFlow("")
    val telegramBotChatId = _telegramBotChatId.asStateFlow()

    private val _slackEnabled = MutableStateFlow(false)
    val slackEnabled = _slackEnabled.asStateFlow()

    private val _slackWebhookUrl = MutableStateFlow("")
    val slackWebhookUrl = _slackWebhookUrl.asStateFlow()

    private val _usePlayConsoleApi = MutableStateFlow(false)
    val usePlayConsoleApi = _usePlayConsoleApi.asStateFlow()

    private val _serviceAccountKeyJson = MutableStateFlow("")
    val serviceAccountKeyJson = _serviceAccountKeyJson.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    fun updateFriendlyName(name: String) { _friendlyName.value = name }
    fun updatePackageName(pkg: String) { _packageName.value = pkg }
    fun updateStoreRegion(region: String) { _storeRegion.value = region }
    fun setTelegramEnabled(enabled: Boolean) { _telegramEnabled.value = enabled }
    fun updateTelegramBotChatId(id: String) { _telegramBotChatId.value = id }
    fun setSlackEnabled(enabled: Boolean) { _slackEnabled.value = enabled }
    fun updateSlackWebhookUrl(url: String) { _slackWebhookUrl.value = url }
    fun setUsePlayConsoleApi(enabled: Boolean) { _usePlayConsoleApi.value = enabled }
    fun updateServiceAccountKeyJson(json: String) { _serviceAccountKeyJson.value = json }

    fun addApp(onSuccess: () -> Unit) {
        val name = _friendlyName.value.trim()
        val pkg = _packageName.value.trim()

        if (name.isEmpty()) {
            _errorMessage.value = "Tên gợi nhớ không được để trống"
            return
        }

        val pkgRegex = "^[a-z][a-z0-9_]*(\\.[a-z0-9_]+)+[0-9a-z_]\$".toRegex(RegexOption.IGNORE_CASE)
        if (!pkgRegex.matches(pkg)) {
            _errorMessage.value = "Định dạng Package Name không hợp lệ (ví dụ: com.company.app)"
            return
        }

        viewModelScope.launch {
            _errorMessage.value = null
            try {
                val regionCode = if (_storeRegion.value.contains("Vietnam")) "VN" else "US"
                
                val newApp = MonitoredApp(
                    friendlyName = name,
                    packageName = pkg,
                    storeRegion = regionCode,
                    status = if (_usePlayConsoleApi.value) AppStatus.DRAFT else AppStatus.IN_REVIEW,
                    telegramEnabled = _telegramEnabled.value,
                    telegramBotChatId = _telegramBotChatId.value,
                    slackEnabled = _slackEnabled.value,
                    slackWebhookUrl = _slackWebhookUrl.value,
                    usePlayConsoleApi = _usePlayConsoleApi.value,
                    serviceAccountKeyJson = _serviceAccountKeyJson.value,
                    currentVersion = "1.0.0",
                    submitVersion = "1.1.0"
                )

                // Insert to Database
                repository.insertApp(newApp)

                // Log initial events
                repository.insertTimelineEvent(
                    AppTimelineEvent(
                        appPackageName = pkg,
                        timestamp = System.currentTimeMillis() - 10000,
                        eventType = "INFO",
                        message = "Initial monitoring set up for $name",
                        version = "1.0.0"
                    )
                )

                repository.insertTimelineEvent(
                    AppTimelineEvent(
                        appPackageName = pkg,
                        timestamp = System.currentTimeMillis(),
                        eventType = "SUBMITTED",
                        message = "Version 1.1.0 submitted for review",
                        version = "1.1.0"
                    )
                )

                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            }
        }
    }
}
