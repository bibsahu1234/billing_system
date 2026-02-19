package com.electricity.bill_system.billing.dto

import java.time.LocalDateTime

data class ComplaintDetailsResponse(
    val complaintId: Long,
    val complaintNumber: String,
    val category: String,
    val subCategory: String,
    val email: String,
    val mobileNumber: String,
    val documentPath: String?,
    val status: String,
    val createdAt: LocalDateTime,
)