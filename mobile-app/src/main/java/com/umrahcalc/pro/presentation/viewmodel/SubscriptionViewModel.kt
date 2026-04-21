package com.umrahcalc.pro.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.umrahcalc.pro.data.model.SubscriptionStatus
import com.umrahcalc.pro.data.model.SubscriptionTier
import com.umrahcalc.pro.data.model.SubscriptionUiState
import com.umrahcalc.pro.data.repository.AuthRepository
import com.umrahcalc.pro.data.repository.SubscriptionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SubscriptionViewModel(
    application: Application,
    private val subscriptionRepository: SubscriptionRepository,
    private val authRepository: AuthRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(SubscriptionUiState())
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()

    fun loadSubscriptionStatus() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser !is com.umrahcalc.pro.data.common.Result.Success || currentUser.data == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "User not authenticated"
                    )
                    return@launch
                }

                val subscriptionStatus = subscriptionRepository.getSubscriptionStatus(currentUser.data.id)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    tier = subscriptionStatus.tier,
                    status = subscriptionStatus
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load subscription: ${e.message}"
                )
            }
        }
    }

    fun startCheckoutFlow(tier: SubscriptionTier) {
        _uiState.value = _uiState.value.copy(isProcessingPayment = true)
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser !is com.umrahcalc.pro.data.common.Result.Success || currentUser.data == null) {
                    _uiState.value = _uiState.value.copy(
                        isProcessingPayment = false,
                        error = "User not authenticated"
                    )
                    return@launch
                }

                val sessionId = subscriptionRepository.createCheckoutSession(currentUser.data.id, tier)
                if (sessionId != null) {
                    openStripeCheckout(sessionId)
                } else {
                    throw Exception("Failed to create checkout session")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessingPayment = false,
                    error = "Payment failed: ${e.message}"
                )
            }
        }
    }

    private fun openStripeCheckout(sessionId: String) {
        try {
            val intent = android.content.Intent(
                android.content.Intent.ACTION_VIEW,
                android.net.Uri.parse("https://checkout.stripe.com/pay/$sessionId")
            )
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            getApplication<Application>().applicationContext.startActivity(intent)
            _uiState.value = _uiState.value.copy(isProcessingPayment = false)
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                isProcessingPayment = false,
                error = "Failed to open checkout: ${e.message}"
            )
        }
    }

    fun cancelSubscription() {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser !is com.umrahcalc.pro.data.common.Result.Success || currentUser.data == null) {
                    _uiState.value = _uiState.value.copy(
                        error = "User not authenticated"
                    )
                    return@launch
                }

                subscriptionRepository.cancelSubscription(currentUser.data.id)
                _uiState.value = _uiState.value.copy(
                    tier = SubscriptionTier.FREE,
                    status = _uiState.value.status?.copy(
                        isActive = false,
                        tier = SubscriptionTier.FREE
                    )
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to cancel subscription: ${e.message}"
                )
            }
        }
    }

    fun updateUsage() {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser !is com.umrahcalc.pro.data.common.Result.Success || currentUser.data == null) {
                    return@launch
                }

                val subscriptionStatus = subscriptionRepository.getSubscriptionStatus(currentUser.data.id)
                _uiState.value = _uiState.value.copy(
                    status = subscriptionStatus
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to update usage: ${e.message}"
                )
            }
        }
    }
}