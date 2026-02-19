package com.electricity.bill_system.billing.dto

data class PaymentResponse(
    val success: Boolean,
    val message: String,
    val paymentId: Long? = null,
    val transactionId: String? = null,
    val amount: Double? = null,
    val status: String? = null
)