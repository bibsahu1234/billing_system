package com.electricity.bill_system.billing.service

import com.electricity.bill_system.billing.dto.BillCreateRequest
import com.electricity.bill_system.billing.dto.BillCreateResponse
import com.electricity.bill_system.billing.dto.BillEnquiryResponse
import com.electricity.bill_system.billing.entity.Bill
import com.electricity.bill_system.billing.exception.BillNotFoundException
import com.electricity.bill_system.billing.exception.DuplicateUniqueServiceNumberException
import com.electricity.bill_system.billing.exception.UserNotFoundException
import com.electricity.bill_system.billing.repository.BillRepository
import com.electricity.bill_system.billing.repository.UserRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class BillService(
    private val billRepository: BillRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun createBill(request: BillCreateRequest): BillCreateResponse {

        if (billRepository.existsByUniqueServiceNumber(request.uniqueServiceNumber)) {
            throw DuplicateUniqueServiceNumberException(request.uniqueServiceNumber)
        }

        val user = userRepository.findById(request.userId)
            .orElseThrow { UserNotFoundException(request.userId) }

        val bill = Bill(
            uniqueServiceNumber = request.uniqueServiceNumber,
            consumerNumber = request.consumerNumber,
            serviceNumber = request.serviceNumber,
            eroName = request.eroName,
            address = request.address,
            currentMonthBill = request.currentMonthBill,
            billDate = request.billDate,
            arrears = request.arrears,
            arrearsAsOnDate = request.arrearsAsOnDate,
            totalAmount = request.totalAmount,
            dueDate = request.dueDate,
            lastMonthPaidDate = request.lastMonthPaidDate,
            amountPaidForCurrentMonth = request.amountPaidForCurrentMonth,
            status = request.status,
            createdAt = LocalDateTime.now(),
            user = user
        )

        val savedBill = billRepository.save(bill)

        val billId = savedBill.id

        if (billId == null) {
            throw IllegalStateException("Failed to generate ID after saving bill")
        }

        return BillCreateResponse(
            id = billId,
            uniqueServiceNumber = savedBill.uniqueServiceNumber,
            consumerNumber = savedBill.consumerNumber,
            totalAmount = savedBill.totalAmount,
            status = savedBill.status,
            createdAt = savedBill.createdAt,
            message = "Bill created successfully"
        )
    }

    fun getBillByUniqueServiceNumber(uniqueServiceNumber: String): BillEnquiryResponse {

        val bill = billRepository.findByUniqueServiceNumber(uniqueServiceNumber)
            ?: throw BillNotFoundException(uniqueServiceNumber)

        return BillEnquiryResponse(
            consumerNumber = bill.consumerNumber,
            uniqueServiceNumber = bill.uniqueServiceNumber,
            eroName = bill.eroName,
            serviceNumber = bill.serviceNumber,
            address = bill.address,
            currentMonthBill = bill.currentMonthBill,
            billDate = bill.billDate,
            arrears = bill.arrears,
            arrearsAsOnDate = bill.arrearsAsOnDate,
            totalAmount = bill.totalAmount,
            dueDate = bill.dueDate,
            lastMonthPaidDate = bill.lastMonthPaidDate,
            amountPaidForCurrentMonth = bill.amountPaidForCurrentMonth,
            status = bill.status
        )
    }

}