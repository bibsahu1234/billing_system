package com.electricity.bill_system.billing.repository

import com.electricity.bill_system.billing.entity.Payment
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PaymentRepository : JpaRepository<Payment, Long> {

}