package com.electricity.bill_system.billing.dto

data class ComplaintListResponse(
    val success: Boolean,
    val message: String,
    val uniqueServiceNumber: String? = null,
    val totalComplaints: Int? = null,
    val complaints: List<ComplaintDetailsResponse>? = null
)