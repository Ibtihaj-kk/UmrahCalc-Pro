package com.umrahcalc.pro.presentation

import android.app.Activity
import android.content.Intent
import com.stripe.android.PaymentConfiguration
import com.stripe.android.PaymentSession
import com.stripe.android.PaymentSessionConfig
import com.stripe.android.model.PaymentMethod

class StripeCheckout(
    private val activity: Activity
) {
    private var paymentSession: PaymentSession? = null

    fun initPaymentSession(
        onPaymentResult: (Boolean, String?) -> Unit,
        onCustomerDataChanged: ((PaymentMethod?) -> Unit)? = null
    ) {
        val config = PaymentSessionConfig.Builder()
            .setPaymentMethodTypes(listOf("card"))
            .build()

        paymentSession = PaymentSession(
            context = activity,
            config = config
        ) { paymentData, _ ->
            if (paymentData == PaymentSession.PaymentDataComplete) {
                onPaymentResult(true, null)
            } else if (paymentData == PaymentSession.PaymentDataError) {
                onPaymentResult(false, "Payment failed")
            }
        }.apply {
            if (onCustomerDataChanged != null) {
                this.setCustomerDataListener { paymentMethod ->
                    onCustomerDataChanged(paymentMethod)
                }
            }
        }
    }

    fun attachPaymentData(
        customerSessionId: String,
        onAttachComplete: (Boolean) -> Unit
    ) {
        paymentSession?.attach(
            customerSessionId,
            object : PaymentSession.CustomerSessionResultListener {
                override fun onCustomerSessionResult(
                    customerSessionId: String?,
                    error: Exception?
                ) {
                    if (error != null) {
                        onAttachComplete(false)
                    } else {
                        onAttachComplete(true)
                    }
                }

                override fun onCustomerSessionResult(
                    customerSessionId: String?,
                    paymentMethod: PaymentMethod?
                ) {
                    onAttachComplete(true)
                }
            }
        )
    }

    fun handlePaymentResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ): Boolean {
        return paymentSession?.onPaymentResult(requestCode, resultCode, data) ?: false
    }

    fun setCustomer(
        customerId: String,
        email: String?
    ) {
        paymentSession?.setCustomer(customerId, email)
    }

    fun setPaymentIntent(clientSecret: String) {
        paymentSession?.setPaymentIntent(clientSecret)
    }

    fun updatePaymentMethod(
        paymentMethodId: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        paymentSession?.updatePaymentMethod(
            paymentMethodId,
            object : PaymentSession.CustomerSessionResultListener {
                override fun onCustomerSessionResult(
                    customerSessionId: String?,
                    error: Exception?
                ) {
                    onComplete(false, error?.message)
                }

                override fun onCustomerSessionResult(
                    customerSessionId: String?,
                    paymentMethod: PaymentMethod?
                ) {
                    onComplete(true, null)
                }
            }
        )
    }

    fun destroy() {
        paymentSession?.destroy()
        paymentSession = null
    }

    companion object {
        fun isStripePaymentIntent(action: String): Boolean {
            return action == "com.stripe.android.action.PAYMENT_INTENT"
        }

        fun isStripeConfirmation(action: String): Boolean {
            return action == "com.stripe.android.action.PAYMENT_CONFIRMATION"
        }
    }
}