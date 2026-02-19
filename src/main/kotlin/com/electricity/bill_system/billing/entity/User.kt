package com.electricity.bill_system.billing.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.time.LocalDateTime
@Entity
@Table(name = "users")
data class User(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null,

    @Column(name = "username", nullable = false, unique = true, length = 50)
    var username: String,

    @Column(name = "name", nullable = false, length = 100)
    var name: String,

    @Column(name = "mobile_number", nullable = false, length = 15)
    var mobileNumber: String,

    @Column(name = "email", nullable = false, unique = true, length = 100)
    var email: String,

    @Column(name = "address", nullable = false, length = 255)
    var address: String,

    @Column(name = "password", nullable = false, length = 100)
    var password: String,

    @Column(name = "hint_question", nullable = false, length = 255)
    var hintQuestion: String,

    @Column(name = "hint_answer", nullable = false, length = 100)
    var hintAnswer: String,

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime,

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    var bills: MutableList<Bill> = mutableListOf()
)