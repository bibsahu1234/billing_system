package com.electricity.bill_system.billing.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "payments")
data class Payment(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null,

    @Column(name = "transaction_id", nullable = false, unique = true, length = 50)
    var transactionId: String,

    @Column(name = "amount", nullable = false)
    var amount: Double,

    @Column(name = "payment_method", nullable = false, length = 20)
    var paymentMethod: String,

    @Column(name = "card_type", nullable = false, length = 20)
    var cardType: String,

    @Column(name = "card_last_four_digits", nullable = false, length = 4)
    var cardLastFourDigits: String,

    @Column(name = "card_holder_name", nullable = false, length = 100)
    var cardHolderName: String,

    @Column(name = "status", nullable = false, length = 20)
    var status: String,

    @Column(name = "payment_date", nullable = false)
    var paymentDate: LocalDateTime,

    @Column(name = "remarks", length = 255)
    var remarks: String? = null,

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_id", nullable = false, unique = true)
    var bill: Bill? = null
)