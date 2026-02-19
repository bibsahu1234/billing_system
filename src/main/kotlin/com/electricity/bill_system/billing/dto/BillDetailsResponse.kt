package com.electricity.bill_system.billing.dto

data class BillDetailsResponse(
    val success: Boolean,
    val message: String,
    val billDetails: BillInfo? = null
) {
    data class BillInfo(
        val billId: Long,
        val uniqueServiceNumber: String,
        val consumerNumber: String,
        val serviceNumber: String,
        val eroName: String,
        val address: String,
        val currentMonthBill: Double,
        val billDate: String,
        val arrears: Double,
        val totalAmount: Double,
        val dueDate: String,
        val billStatus: String,
        val paymentDetails: PaymentInfo? = null
    )

    data class PaymentInfo(
        val paymentId: Long,
        val transactionId: String,
        val amount: Double,
        val paymentMethod: String,
        val cardType: String,
        val cardHolderName: String,
        val cardLastFourDigits: String,
        val paymentStatus: String,
        val paymentDate: String
    )
}