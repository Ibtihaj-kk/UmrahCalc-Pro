package com.umrahcalc.pro.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.User
import com.umrahcalc.pro.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()
    
    val isAuthenticated: StateFlow<Boolean> = _user
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadCurrentUser()
    }

    fun loadCurrentUser() {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                when (val result = authRepository.getCurrentUser()) {
                    is Result.Success -> _user.value = result.data
                    is Result.Error   -> _error.value = result.exception.message ?: "Failed to load user"
                }
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _user.value = null
        }
    }

    fun login(email: String, pass: String) {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            when (val r = authRepository.login(email, pass)) {
                is Result.Success -> _user.value = r.data
                is Result.Error -> _error.value = r.exception.message
            }
            _isLoading.value = false
        }
    }

    fun signup(email: String, pass: String, name: String) {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            when (val r = authRepository.signup(email, pass, name)) {
                is Result.Success -> _user.value = r.data
                is Result.Error -> _error.value = r.exception.message
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}