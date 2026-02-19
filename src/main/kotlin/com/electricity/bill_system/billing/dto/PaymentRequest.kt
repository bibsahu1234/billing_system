package com.electricity.bill_system.billing.dto

data class PaymentRequest(
    val billId: Long,
    val paymentMethod: String,  // CREDIT_CARD, DEBIT_CARD, PAYPAL
    val amount: Double,
    val nameOnCard: String,
    val cardNumber: String,
    val expirationDate: String,  // MM/YYYY
    val cvv: String
)