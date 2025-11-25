package com.example.demoapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demoapplication.data.ApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isWicketRunning: Boolean = false,
    val isBoundaryRunning: Boolean = false,
    val agentStatus: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val userId: String = ""
)

@HiltViewModel
class HomeViewModel @Inject constructor(private val apiRepository: ApiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun onWicketToggled(isRunning: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                if (isRunning) {
                    apiRepository.startJar("Wicket.jar", uiState.value.userId)
                } else {
                    apiRepository.stopJar("Wicket.jar", uiState.value.userId)
                }
                _uiState.update { it.copy(isLoading = false, isWicketRunning = isRunning, isBoundaryRunning = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to toggle Wicket: ${e.message}") }
            }
        }
    }

    fun onBoundaryToggled(isRunning: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                if (isRunning) {
                    apiRepository.startJar("Boundary.jar", uiState.value.userId)
                } else {
                    apiRepository.stopJar("Boundary.jar", uiState.value.userId)
                }
                _uiState.update { it.copy(isLoading = false, isBoundaryRunning = isRunning, isWicketRunning = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to toggle Boundary: ${e.message}") }
            }
        }
    }

    fun checkAgentStatus(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, userId = userId) }
            try {
                val status = apiRepository.getAgentStatus(userId)
                _uiState.update { it.copy(isLoading = false, agentStatus = status.status) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to get agent status: ${e.message}") }
            }
        }
    }
}