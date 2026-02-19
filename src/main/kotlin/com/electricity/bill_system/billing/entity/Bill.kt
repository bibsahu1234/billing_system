package com.electricity.bill_system.billing.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "bills")
data class Bill(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null,

    @Column(name = "unique_service_number", nullable = false, unique = true, length = 50)
    var uniqueServiceNumber: String,

    @Column(name = "consumer_number", nullable = false, length = 50)
    var consumerNumber: String,

    @Column(name = "service_number", nullable = false, length = 50)
    var serviceNumber: String,

    @Column(name = "ero_name", nullable = false, length = 100)
    var eroName: String,

    @Column(name = "address", nullable = false, length = 255)
    var address: String,

    @Column(name = "current_month_bill", nullable = false)
    var currentMonthBill: Double,

    @Column(name = "bill_date", nullable = false)
    var billDate: LocalDate,

    @Column(name = "arrears", nullable = false)
    var arrears: Double,

    @Column(name = "arrears_as_on_date", nullable = false)
    var arrearsAsOnDate: LocalDate,

    @Column(name = "total_amount", nullable = false)
    var totalAmount: Double,

    @Column(name = "due_date", nullable = false)
    var dueDate: LocalDate,

    @Column(name = "last_month_paid_date")
    var lastMonthPaidDate: LocalDate? = null,

    @Column(name = "amount_paid_for_current_month")
    var amountPaidForCurrentMonth: Double? = null,

    @Column(name = "status", nullable = false, length = 20)
    var status: String, // PAID, UNPAID, OVERDUE

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User? = null,

    @OneToOne(mappedBy = "bill", cascade = [CascadeType.ALL], orphanRemoval = true)
    var complaint: Complaint? = null,

    @OneToOne(mappedBy = "bill", cascade = [CascadeType.ALL], orphanRemoval = true)
    var payment: Payment? = null
)