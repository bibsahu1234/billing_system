package com.electricity.bill_system.billing.repository

import com.electricity.bill_system.billing.entity.Complaint
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface ComplaintRepository : JpaRepository<Complaint, Long> {

    // Check if this specific bill already has a complaint
    fun existsByBillId(billId: Long): Boolean

    @Query("SELECT c FROM Complaint c JOIN FETCH c.bill b WHERE b.uniqueServiceNumber = :uniqueServiceNumber ORDER BY c.createdAt DESC")
    fun findComplaintsByUniqueServiceNumber(@Param("uniqueServiceNumber") uniqueServiceNumber: String): List<Complaint>

}