package com.example.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AppTimelineEvent
import com.example.domain.model.MonitoredApp
import com.example.domain.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ActivityLogViewModel(private val repository: AppRepository) : ViewModel() {

    val timelineEvents: StateFlow<List<Pair<AppTimelineEvent, MonitoredApp?>>> = combine(
        repository.getAllTimelineEvents(),
        repository.getAllApps()
    ) { events, apps ->
        events.map { event ->
            val matchingApp = apps.find { it.packageName == event.appPackageName }
            Pair(event, matchingApp)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
}
