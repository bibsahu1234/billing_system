package com.electricity.bill_system.billing.dto

import java.time.LocalDateTime

data class RegistrationResponse(
    val id: Long,
    val username: String,
    val name: String,
    val email: String,
    val mobileNumber: String,
    val address: String,
    val createdAt: LocalDateTime,
    val message: String
)