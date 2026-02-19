package com.electricity.bill_system.billing.dto

import java.time.LocalDate

data class BillCreateRequest(
    val uniqueServiceNumber: String,
    val consumerNumber: String,
    val serviceNumber: String,
    val eroName: String,
    val address: String,
    val currentMonthBill: Double,
    val billDate: LocalDate,
    val arrears: Double,
    val arrearsAsOnDate: LocalDate,
    val totalAmount: Double,
    val dueDate: LocalDate,
    val lastMonthPaidDate: LocalDate?,
    val amountPaidForCurrentMonth: Double?,
    val status: String,
    val userId: Long
)