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
@Table(name = "complaints")
data class Complaint(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null,

    @Column(name = "complaint_number", nullable = false, unique = true, length = 50)
    var complaintNumber: String,

    @Column(name = "category", nullable = false, length = 50)
    var category: String,

    @Column(name = "sub_category", nullable = false, length = 50)
    var subCategory: String,

    @Column(name = "email", nullable = false, length = 100)
    var email: String,

    @Column(name = "mobile_number", nullable = false, length = 15)
    var mobileNumber: String,

    @Column(name = "document_path", length = 255)
    var documentPath: String? = null,

    @Column(name = "status", nullable = false, length = 20)
    var status: String = "OPEN",

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    // One-to-One relationship with Bill
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_id", nullable = false, unique = true)
    var bill: Bill? = null
)