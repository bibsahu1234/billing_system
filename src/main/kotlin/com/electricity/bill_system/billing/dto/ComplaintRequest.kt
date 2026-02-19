package com.electricity.bill_system.billing.dto

data class ComplaintRequest(
    val uniqueServiceNumber: String,
    val category: String,
    val subCategory: String,
    val email: String,
    val mobileNumber: String
)