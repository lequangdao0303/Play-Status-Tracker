package com.example.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AppStatus
import com.example.domain.model.MonitoredApp
import com.example.domain.repository.AppRepository
import com.example.domain.usecase.GetAppStatusUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: AppRepository,
    private val getAppStatusUseCase: GetAppStatusUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow("All")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // Expose filtered list dynamically
    val filteredApps: StateFlow<List<MonitoredApp>> = combine(
        repository.getAllApps(),
        _searchQuery,
        _selectedFilter
    ) { apps, query, filter ->
        // Populate mock initial data if database is empty to give user immediate items to test
        if (apps.isEmpty()) {
            populateInitialMockData()
            apps
        } else {
            apps.filter { app ->
                val matchesQuery = app.friendlyName.contains(query, ignoreCase = true) || 
                                   app.packageName.contains(query, ignoreCase = true)
                val matchesFilter = when (filter) {
                    "All" -> true
                    "In Review" -> app.status == AppStatus.IN_REVIEW
                    "Approved" -> app.status == AppStatus.APPROVED
                    "Live" -> app.status == AppStatus.LIVE
                    "Rejected" -> app.status == AppStatus.REJECTED
                    else -> true
                }
                matchesQuery && matchesFilter
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun deleteApp(app: MonitoredApp) {
        viewModelScope.launch {
            repository.deleteApp(app)
        }
    }

    fun triggerManualCheck(packageName: String) {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                getAppStatusUseCase(packageName)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun triggerCheckAll() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                filteredApps.value.forEach { app ->
                    getAppStatusUseCase(app.packageName)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private fun populateInitialMockData() {
        viewModelScope.launch {
            val mockApps = listOf(
                MonitoredApp(
                    friendlyName = "Customer App Pro",
                    packageName = "com.company.customerapp",
                    status = AppStatus.IN_REVIEW,
                    currentVersion = "2.0.1",
                    submitVersion = "2.1.0",
                    storeRegion = "VN",
                    autoMonitor = true
                ),
                MonitoredApp(
                    friendlyName = "Admin Panel",
                    packageName = "com.company.admin",
                    status = AppStatus.LIVE,
                    currentVersion = "2.1.0",
                    submitVersion = "2.1.0",
                    storeRegion = "US",
                    autoMonitor = true
                ),
                MonitoredApp(
                    friendlyName = "Driver App",
                    packageName = "com.company.driver",
                    status = AppStatus.APPROVED,
                    currentVersion = "1.5.0",
                    submitVersion = "1.6.0",
                    storeRegion = "VN",
                    autoMonitor = false
                ),
                MonitoredApp(
                    friendlyName = "Merchant App",
                    packageName = "com.company.merchant",
                    status = AppStatus.REJECTED,
                    currentVersion = "1.2.0",
                    submitVersion = "1.3.0",
                    storeRegion = "VN",
                    autoMonitor = true
                )
            )

            mockApps.forEach { app ->
                repository.insertApp(app)
            }
        }
    }
}
