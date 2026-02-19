package com.electricity.bill_system.billing.controller

import com.electricity.bill_system.billing.dto.BillDetailsResponse
import com.electricity.bill_system.billing.dto.PaymentRequest
import com.electricity.bill_system.billing.dto.PaymentResponse
import com.electricity.bill_system.billing.service.PaymentService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/payment")
class PaymentController(private val paymentService: PaymentService) {


    @PostMapping("/process")
    fun processPayment(@RequestBody request: PaymentRequest): ResponseEntity<PaymentResponse> {

        return try {
            val response = paymentService.processPayment(request)
            ResponseEntity.ok(response)

        } catch (e: Exception) {
            ResponseEntity.badRequest().body(
                PaymentResponse(
                    success = false,
                    message = e.message ?: "Payment failed"
                )
            )
        }
    }


    @GetMapping("/bill/{transactionId}")
    fun getBillDetailsByTransactionId(@PathVariable transactionId: String): ResponseEntity<BillDetailsResponse> {

        return try {
            val response = paymentService.getBillDetailsByTransactionId(transactionId)
            ResponseEntity.ok(response)

        } catch (e: Exception) {
            ResponseEntity.badRequest().body(
                BillDetailsResponse(
                    success = false,
                    message = e.message ?: "Failed to retrieve bill details"
                )
            )
        }
    }

}
