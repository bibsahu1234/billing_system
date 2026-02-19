package com.electricity.bill_system.billing.dto

import java.time.LocalDate

data class BillEnquiryResponse(
    // Bill Identification
    val consumerNumber: String,
    val uniqueServiceNumber: String,
    val eroName: String,
    val serviceNumber: String,
    val address: String,

    // Billing Details
    val currentMonthBill: Double,
    val billDate: LocalDate,
    val arrears: Double,
    val arrearsAsOnDate: LocalDate,
    val totalAmount: Double,
    val dueDate: LocalDate,

    // Payment Details Section
    val lastMonthPaidDate: LocalDate?,
    val amountPaidForCurrentMonth: Double?,

    // Status
    val status: String
)