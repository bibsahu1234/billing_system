package com.electricity.bill_system.billing.dto

data class RegistrationRequest(
    val username: String,
    val name: String,
    val mobileNumber: String,
    val email: String,
    val confirmEmail: String,
    val address: String,
    val password: String,
    val hintQuestion: String,
    val hintAnswer: String
)
