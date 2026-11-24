package com.sixteenhalves.orangeadmin.viewmodels

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.material3.SnackbarHostState
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sixteenhalves.orangeadmin.domain.BiometricPreference
import com.sixteenhalves.orangeadmin.domain.EventManager
import com.sixteenhalves.orangeadmin.domain.ApplicationState
import com.sixteenhalves.orangeadmin.domain.NotificationPreferences
import com.sixteenhalves.orangeadmin.domain.SessionManager
import com.sixteenhalves.orangeadmin.domain.ThemePreference
import com.sixteenhalves.orangeadmin.domain.User
import com.sixteenhalves.orangeadmin.ntwk.BranchCreateRequest
import com.sixteenhalves.orangeadmin.ntwk.BranchDetailDto
import com.sixteenhalves.orangeadmin.ntwk.BranchDto
import com.sixteenhalves.orangeadmin.ntwk.DashboardStatsResponse
import com.sixteenhalves.orangeadmin.ntwk.InventoryItemDto
import com.sixteenhalves.orangeadmin.ntwk.InventoryItemRequest
import com.sixteenhalves.orangeadmin.repository.BiometricRepository
import com.sixteenhalves.orangeadmin.repository.SettingsPreferencesRepository
import com.sixteenhalves.orangeadmin.repository.UserRepository
import com.sixteenhalves.orangeadmin.utils.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import okhttp3.MultipartBody
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel
    @Inject
    constructor(
        private val userRepository: UserRepository,
        private val biometricRepository: BiometricRepository,
        private val settingsPreferencesRepository: SettingsPreferencesRepository,
        private val sessionManager: SessionManager
    ) : ViewModel() {
        private val _user = MutableStateFlow<User?>(null)
        val user: StateFlow<User?> = _user.asStateFlow()

        private val _branches = MutableStateFlow<List<BranchDto>>(emptyList())
        val branches: StateFlow<List<BranchDto>> = _branches.asStateFlow()

        private val _isLoadingBranches = MutableStateFlow(false)
        val isLoadingBranches: StateFlow<Boolean> = _isLoadingBranches.asStateFlow()

        private val _branchesError = MutableStateFlow<String?>(null)
        val branchesError: StateFlow<String?> = _branchesError.asStateFlow()

        private val _inventory = MutableStateFlow<List<InventoryItemDto>>(emptyList())
        val inventory: StateFlow<List<InventoryItemDto>> = _inventory.asStateFlow()

        private val _isLoadingInventory = MutableStateFlow(false)
        val isLoadingInventory: StateFlow<Boolean> = _isLoadingInventory.asStateFlow()

        private val _inventoryError = MutableStateFlow<String?>(null)
        val inventoryError: StateFlow<String?> = _inventoryError.asStateFlow()

        private val _dashboardStats = MutableStateFlow<DashboardStatsResponse?>(null)
        val dashboardStats: StateFlow<DashboardStatsResponse?> = _dashboardStats.asStateFlow()

        private val _isLoadingDashboard = MutableStateFlow(false)
        val isLoadingDashboard: StateFlow<Boolean> = _isLoadingDashboard.asStateFlow()

        private val _dashboardError = MutableStateFlow<String?>(null)
        val dashboardError: StateFlow<String?> = _dashboardError.asStateFlow()

        private val _mainApplicationState = MutableStateFlow<ApplicationState>(ApplicationState.Idle)
        val mainApplicationState = _mainApplicationState.asStateFlow()

        val themePreference: StateFlow<ThemePreference> =
            settingsPreferencesRepository.themePreference.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = ThemePreference.SYSTEM_DEFAULT,
            )

        val notificationPreferences: StateFlow<NotificationPreferences> =
            settingsPreferencesRepository.notificationPreferences.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = NotificationPreferences(),
            )

        val biometricPreference: StateFlow<BiometricPreference> =
            settingsPreferencesRepository
                .biometricsPreference
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = BiometricPreference(),
                )

        val snackbarHostState = SnackbarHostState()

        init {
            viewModelScope.launch {
                sessionManager.isSessionValid.collect { isValid ->
                    if (!isValid) {
                        _mainApplicationState.value = ApplicationState.Unauthenticated
                        _user.value = null
                    }
                }
            }
            
            _mainApplicationState.value = ApplicationState.Loading
            viewModelScope.launch {
                try {
                    val result = userRepository.getUser()
                    val user = result.getOrNull()
                    _user.value = user
                    
                    if (user != null) {
                        _mainApplicationState.value = ApplicationState.Authenticated()
                        loadBranches()
                        loadInventory()
                        loadDashboardStats()
                    } else {
                        _mainApplicationState.value = ApplicationState.Unauthenticated
                    }
                } catch (e: Exception) {
                    Log.e("MAIN VIEW MODEL", "Error: ${e.message}")
                    _mainApplicationState.value = ApplicationState.Unauthenticated
                }
            }
        }

        fun loadBranches() {
            viewModelScope.launch {
                _isLoadingBranches.value = true
                _branchesError.value = null
                try {
                    val result = userRepository.getBranches()
                    if (result.isSuccess) {
                        _branches.value = result.getOrDefault(emptyList())
                    } else {
                        _branchesError.value = result.exceptionOrNull()?.message ?: "Failed to load branches"
                    }
                } catch (e: Exception) {
                    _branchesError.value = e.message ?: "Network error loading branches"
                } finally {
                    _isLoadingBranches.value = false
                }
            }
        }

        fun loadInventory() {
            viewModelScope.launch {
                _isLoadingInventory.value = true
                _inventoryError.value = null
                try {
                    val result = userRepository.getInventory()
                    if (result.isSuccess) {
                        _inventory.value = result.getOrDefault(emptyList())
                    } else {
                        _inventoryError.value = result.exceptionOrNull()?.message ?: "Failed to load inventory"
                    }
                } catch (e: Exception) {
                    _inventoryError.value = e.message ?: "Network error loading inventory"
                } finally {
                    _isLoadingInventory.value = false
                }
            }
        }

        fun loadDashboardStats() {
            viewModelScope.launch {
                _isLoadingDashboard.value = true
                _dashboardError.value = null
                try {
                    val result = userRepository.getDashboardStats()
                    if (result.isSuccess) {
                        _dashboardStats.value = result.getOrNull()
                    } else {
                        _dashboardError.value = result.exceptionOrNull()?.message ?: "Failed to load dashboard stats"
                    }
                } catch (e: Exception) {
                    _dashboardError.value = e.message ?: "Network error loading dashboard stats"
                } finally {
                    _isLoadingDashboard.value = false
                }
            }
        }

        suspend fun getBranchDetail(branchId: String): Result<BranchDetailDto> {
            return try {
                userRepository.getBranchDetail(branchId)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        fun createBranch(request: BranchCreateRequest, onSuccess: () -> Unit, onError: (String) -> Unit) {
            viewModelScope.launch {
                try {
                    val result = userRepository.createBranch(request)
                    if (result.isSuccess) {
                        triggerEvent("Branch created successfully!")
                        loadBranches()
                        onSuccess()
                    } else {
                        val msg = result.exceptionOrNull()?.message ?: "Failed to create branch"
                        triggerEvent(msg)
                        onError(msg)
                    }
                } catch (e: Exception) {
                    val msg = e.message ?: "Network error"
                    triggerEvent(msg)
                    onError(msg)
                }
            }
        }

        fun addInventoryItem(request: InventoryItemRequest, onSuccess: () -> Unit, onError: (String) -> Unit) {
            viewModelScope.launch {
                try {
                    val result = userRepository.addInventoryItem(request)
                    if (result.isSuccess) {
                        triggerEvent("Inventory item added successfully!")
                        loadInventory()
                        onSuccess()
                    } else {
                        val msg = result.exceptionOrNull()?.message ?: "Failed to add item"
                        triggerEvent(msg)
                        onError(msg)
                    }
                } catch (e: Exception) {
                    val msg = e.message ?: "Network error"
                    triggerEvent(msg)
                    onError(msg)
                }
            }
        }

        fun updateUserProfile(name: String?, email: String?, avatar: MultipartBody.Part?, onSuccess: () -> Unit) {
            viewModelScope.launch {
                try {
                    val result = userRepository.updateUserProfile(name, email, avatar)
                    if (result.isSuccess) {
                        triggerEvent("Profile updated successfully!")
                        val userResult = userRepository.getUser()
                        _user.value = userResult.getOrNull()
                        onSuccess()
                    } else {
                        triggerEvent(result.exceptionOrNull()?.message ?: "Failed to update profile")
                    }
                } catch (e: Exception) {
                    triggerEvent(e.message ?: "Network error updating profile")
                }
            }
        }

        fun triggerEvent(message: String) {
            EventManager.triggerEvent(EventManager.AppEvent.ShowEvent(message))
        }

        fun isBiometricsAvailable(context: Context): Boolean = biometricRepository.isBiometricAvailable(context)

        fun showBiometricPrompt(
            activity: FragmentActivity,
            onSuccess: () -> Unit = {},
            onFailure: () -> Unit = {},
        ) {
            biometricRepository.showBiometricPrompt(
                activity = activity,
                onFailure = onFailure,
                onSuccess = onSuccess,
            )
        }

        fun updateTheme(themePreference: ThemePreference) {
            viewModelScope.launch {
                settingsPreferencesRepository.updateThemePreference(themePreference)
            }
        }

        fun updateNotificationPreferences(lowStockAlerts: Boolean? = null) {
            viewModelScope.launch {
                settingsPreferencesRepository.updateNotificationPreference(
                    lowStockAlerts = lowStockAlerts,
                )
            }
        }

        fun updateBiometricPreference(enabled: Boolean) {
            viewModelScope.launch {
                settingsPreferencesRepository.updateBiometricPreference(
                    enabled = enabled,
                )
            }
        }

        @RequiresApi(Build.VERSION_CODES.R)
        fun promptEnrollBiometric(context: Context) {
            biometricRepository.promptEnrollBiometric(context)
        }

        fun logout() {
            sessionManager.clearSession()
        }
        
        fun setAuthenticated(userId: String? = null) {
            _mainApplicationState.value = ApplicationState.Authenticated(userId)
        }
        
        fun testNotification(context: Context) {
            val currentPrefs = notificationPreferences.value
            NotificationHelper.showLowStockNotification(
                context = context,
                itemName = "Navel Oranges",
                remainingStock = 2,
                preferences = currentPrefs,
            )
        }
    }
