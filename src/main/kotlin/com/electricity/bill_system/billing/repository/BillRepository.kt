package com.electricity.bill_system.billing.repository

import com.electricity.bill_system.billing.entity.Bill
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface BillRepository : JpaRepository<Bill, Long> {

    fun findByUniqueServiceNumber(uniqueServiceNumber: String): Bill

    fun existsByUniqueServiceNumber(uniqueServiceNumber: String): Boolean

    @Query("SELECT b FROM Bill b LEFT JOIN FETCH b.payment p WHERE p.transactionId = :transactionId")
    fun findByPaymentTransactionId(@Param("transactionId") transactionId: String): Optional<Bill>

}