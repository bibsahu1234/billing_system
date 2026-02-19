package com.electricity.bill_system.billing.dto

import java.time.LocalDateTime

data class BillCreateResponse(
    val id: Long,
    val uniqueServiceNumber: String,
    val consumerNumber: String,
    val totalAmount: Double,
    val status: String,
    val createdAt: LocalDateTime,
    val message: String
)