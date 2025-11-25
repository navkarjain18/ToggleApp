package com.example.demoapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demoapplication.data.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val isLoading: Boolean = true,
    val isLoggedIn: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(private val userPreferencesRepository: UserPreferencesRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val isLoggedIn = userPreferencesRepository.isLoggedIn.first()
            _uiState.update { it.copy(isLoading = false, isLoggedIn = isLoggedIn) }
        }
    }

    fun login() {
        viewModelScope.launch {
            userPreferencesRepository.setLoggedIn(true)
            _uiState.update { it.copy(isLoggedIn = true) }
        }
    }

    fun logout() {
        viewModelScope.launch {
            userPreferencesRepository.setLoggedIn(false)
            _uiState.update { it.copy(isLoggedIn = false) }
        }
    }
}