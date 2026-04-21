package com.umrahcalc.pro.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.User
import com.umrahcalc.pro.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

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
                val result = authRepository.getCurrentUser()
                if (result is Result.Success) {
                    _user.value = result.data
                } else {
                    _error.value = "Failed to load user"
                }
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateProfile(name: String?, email: String?, phone: String?) {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser !is Result.Success || currentUser.data == null) {
                    _error.value = "User not authenticated"
                    _isLoading.value = false
                    return@launch
                }

                val updatedUser = currentUser.data.copy(
                    name = name ?: currentUser.data.name,
                    email = email ?: currentUser.data.email,
                    phone = phone ?: currentUser.data.phone
                )

                when (val result = authRepository.updateUser(updatedUser)) {
                    is Result.Success -> {
                        _user.value = result.data
                    }
                    is Result.Error -> {
                        _error.value = result.exception.message ?: "Failed to update profile"
                    }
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
        }
    }

    fun clearError() {
        _error.value = null
    }
}