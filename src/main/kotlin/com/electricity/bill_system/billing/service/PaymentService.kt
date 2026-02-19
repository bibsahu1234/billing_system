package com.electricity.bill_system.billing.service

import com.electricity.bill_system.billing.dto.BillDetailsResponse
import com.electricity.bill_system.billing.dto.PaymentRequest
import com.electricity.bill_system.billing.dto.PaymentResponse
import com.electricity.bill_system.billing.entity.Payment
import com.electricity.bill_system.billing.repository.BillRepository
import com.electricity.bill_system.billing.repository.PaymentRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID


@Service
class PaymentService(private val paymentRepository: PaymentRepository,
                     private val billRepository: BillRepository) {


    @Transactional
    fun processPayment(request: PaymentRequest): PaymentResponse {

        // 1. Find Bill
        val bill = billRepository.findById(request.billId)
            .orElseThrow { RuntimeException("Bill not found") }

        // 2. Check if already paid
        if (bill.payment != null && bill.payment!!.status == "SUCCESS") {
            throw RuntimeException("Bill already paid")
        }

        // 3. Check amount matches
        if (request.amount != bill.totalAmount) {
            throw RuntimeException("Amount does not match bill total")
        }

        // 4. Basic card validations
        validateCardDetails(request)

        // 5. Create payment
        val payment = Payment(
            transactionId = "TXN-${UUID.randomUUID().toString().take(10).uppercase()}",
            amount = request.amount,
            paymentMethod = request.paymentMethod,
            cardType = getCardType(request.cardNumber),
            cardLastFourDigits = request.cardNumber.takeLast(4),
            cardHolderName = request.nameOnCard,
            status = "SUCCESS",
            paymentDate = LocalDateTime.now(),
            remarks = "Payment completed",
            bill = bill
        )

        // 6. Link to bill
        bill.payment = payment
        bill.status = "PAID"
        bill.amountPaidForCurrentMonth = request.amount
        bill.lastMonthPaidDate = LocalDate.now()

        // 7. Save
        billRepository.save(bill)

        // 8. Return success response
        return PaymentResponse(
            success = true,
            message = "Payment successful",
            paymentId = payment.id!!,
            transactionId = payment.transactionId,
            amount = payment.amount,
            status = payment.status
        )
    }

    private fun validateCardDetails(request: PaymentRequest) {

        // Check card number length
        if (request.cardNumber.length < 13 || request.cardNumber.length > 19) {
            throw RuntimeException("Invalid card number length")
        }

        // Check if card number is only digits
        if (!request.cardNumber.all { it.isDigit() }) {
            throw RuntimeException("Card number must contain only digits")
        }

        // Check CVV length
        if (request.cvv.length < 3 || request.cvv.length > 4) {
            throw RuntimeException("Invalid CVV")
        }

        // Check name is not empty
        if (request.nameOnCard.isBlank()) {
            throw RuntimeException("Name on card is required")
        }
    }

    private fun getCardType(cardNumber: String): String {
        return when {
            cardNumber.startsWith("4") -> "VISA"
            cardNumber.startsWith("5") -> "MASTERCARD"
            cardNumber.startsWith("3") -> "AMEX"
            else -> "OTHER"
        }
    }

    @Transactional
    fun getBillDetailsByTransactionId(transactionId: String): BillDetailsResponse {

        // 1. Find bill by transaction ID
        val bill = billRepository.findByPaymentTransactionId(transactionId)
            .orElseThrow { RuntimeException("Bill not found for transaction ID: $transactionId") }

        // 2. Get payment details
        val payment = bill.payment

        val paymentInfo = payment?.let {
            BillDetailsResponse.PaymentInfo(
                paymentId = it.id!!,
                transactionId = it.transactionId,
                amount = it.amount,
                paymentMethod = it.paymentMethod,
                cardType = it.cardType,
                cardHolderName = it.cardHolderName,
                cardLastFourDigits = it.cardLastFourDigits,
                paymentStatus = it.status,
                paymentDate = it.paymentDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"))
            )
        }

        // 3. Build bill info
        val billInfo = BillDetailsResponse.BillInfo(
            billId = bill.id!!,
            uniqueServiceNumber = bill.uniqueServiceNumber,
            consumerNumber = bill.consumerNumber,
            serviceNumber = bill.serviceNumber,
            eroName = bill.eroName,
            address = bill.address,
            currentMonthBill = bill.currentMonthBill,
            billDate = bill.billDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")),
            arrears = bill.arrears,
            totalAmount = bill.totalAmount,
            dueDate = bill.dueDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")),
            billStatus = bill.status,
            paymentDetails = paymentInfo
        )

        // 4. Return response WITH billDetails
        return BillDetailsResponse(
            success = true,
            message = "Bill details retrieved successfully",
            billDetails = billInfo
        )
    }


}

