package com.electricity.bill_system.billing.controller

import com.electricity.bill_system.billing.dto.BillDetailsResponse
import com.electricity.bill_system.billing.dto.PaymentRequest
import com.electricity.bill_system.billing.dto.PaymentResponse
import com.electricity.bill_system.billing.repository.BillRepository
import com.electricity.bill_system.billing.repository.ComplaintRepository
import com.electricity.bill_system.billing.repository.UserRepository
import com.electricity.bill_system.billing.service.PaymentService
import com.fasterxml.jackson.databind.ObjectMapper
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.verify
import org.mockito.kotlin.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.servlet.function.RequestPredicates.contentType
import kotlin.test.Test

@WebMvcTest(PaymentController::class)
class PaymentControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockkBean
    private lateinit var billRepository: BillRepository

    @MockkBean
    private lateinit var userRepository: UserRepository

    @MockkBean
    private lateinit var complaintRepository: ComplaintRepository

    @MockkBean
    private lateinit var paymentService: PaymentService

    @Test
    fun `should process payment successfully and return 200 OK`() {
        // Arrange
        val request = PaymentRequest(
            billId = 1L,
            amount = 600.00,
            paymentMethod = "CARD",
            cardNumber = "4111111111111111",
            nameOnCard = "John Doe",
            expirationDate = "12/25",  // ← Fixed
            cvv = "123"
        )

        val response = PaymentResponse(
            success = true,
            message = "Payment successful",
            paymentId = 1L,
            transactionId = "TXN-ABC123",
            amount = 600.00,
            status = "SUCCESS"
        )

        every { paymentService.processPayment(request) } returns response

        // Act & Assert
        mockMvc.post("/api/payment/process") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.success") { value(true) }
            jsonPath("$.message") { value("Payment successful") }
            jsonPath("$.paymentId") { value(1) }
            jsonPath("$.transactionId") { value("TXN-ABC123") }
            jsonPath("$.amount") { value(600.00) }
            jsonPath("$.status") { value("SUCCESS") }
        }

        verify(exactly = 1) { paymentService.processPayment(request) }
    }

    @Test
    fun `should retrieve bill details by transaction ID and return 200 OK`() {
        // Arrange
        val transactionId = "TXN-ABC123"

        val paymentInfo = BillDetailsResponse.PaymentInfo(
            paymentId = 1L,
            transactionId = transactionId,
            amount = 600.00,
            paymentMethod = "CARD",
            cardType = "VISA",
            cardHolderName = "John Doe",
            cardLastFourDigits = "1111",
            paymentStatus = "SUCCESS",
            paymentDate = "20-01-2024 15:30:45"
        )

        val billInfo = BillDetailsResponse.BillInfo(
            billId = 1L,
            uniqueServiceNumber = "USN123456",
            consumerNumber = "CN789012",
            serviceNumber = "SN345678",
            eroName = "East Region Office",
            address = "456 Oak Avenue",
            currentMonthBill = 500.00,
            billDate = "15-01-2024",
            arrears = 100.00,
            totalAmount = 600.00,
            dueDate = "15-02-2024",
            billStatus = "PAID",
            paymentDetails = paymentInfo
        )

        val response = BillDetailsResponse(
            success = true,
            message = "Bill details retrieved successfully",
            billDetails = billInfo
        )

        every { paymentService.getBillDetailsByTransactionId(transactionId) } returns response

        // Act & Assert
        mockMvc.get("/api/payment/bill/{transactionId}", transactionId)
            .andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("$.success") { value(true) }
                jsonPath("$.message") { value("Bill details retrieved successfully") }

                // Bill details
                jsonPath("$.billDetails.billId") { value(1) }
                jsonPath("$.billDetails.uniqueServiceNumber") { value("USN123456") }
                jsonPath("$.billDetails.consumerNumber") { value("CN789012") }
                jsonPath("$.billDetails.serviceNumber") { value("SN345678") }
                jsonPath("$.billDetails.eroName") { value("East Region Office") }
                jsonPath("$.billDetails.address") { value("456 Oak Avenue") }
                jsonPath("$.billDetails.currentMonthBill") { value(500.00) }
                jsonPath("$.billDetails.billDate") { value("15-01-2024") }
                jsonPath("$.billDetails.arrears") { value(100.00) }
                jsonPath("$.billDetails.totalAmount") { value(600.00) }
                jsonPath("$.billDetails.dueDate") { value("15-02-2024") }
                jsonPath("$.billDetails.billStatus") { value("PAID") }

                // Payment details
                jsonPath("$.billDetails.paymentDetails.paymentId") { value(1) }
                jsonPath("$.billDetails.paymentDetails.transactionId") { value(transactionId) }
                jsonPath("$.billDetails.paymentDetails.amount") { value(600.00) }
                jsonPath("$.billDetails.paymentDetails.paymentMethod") { value("CARD") }
                jsonPath("$.billDetails.paymentDetails.cardType") { value("VISA") }
                jsonPath("$.billDetails.paymentDetails.cardHolderName") { value("John Doe") }
                jsonPath("$.billDetails.paymentDetails.cardLastFourDigits") { value("1111") }
                jsonPath("$.billDetails.paymentDetails.paymentStatus") { value("SUCCESS") }
                jsonPath("$.billDetails.paymentDetails.paymentDate") { value("20-01-2024 15:30:45") }
            }

        verify(exactly = 1) { paymentService.getBillDetailsByTransactionId(transactionId) }
    }
}