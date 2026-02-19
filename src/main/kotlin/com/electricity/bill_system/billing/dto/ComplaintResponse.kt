package com.electricity.bill_system.billing.dto

data class ComplaintResponse(
    val success: Boolean,
    val message: String,
    val complaintNumber: String? = null,
    val complaintId: Long? = null
)