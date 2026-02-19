package com.electricity.bill_system.billing.controller


import com.electricity.bill_system.billing.repository.BillRepository
import com.electricity.bill_system.billing.repository.ComplaintRepository
import com.electricity.bill_system.billing.repository.PaymentRepository
import com.electricity.bill_system.billing.repository.UserRepository
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.verify
import com.electricity.bill_system.billing.dto.BillCreateRequest
import com.electricity.bill_system.billing.dto.BillCreateResponse
import com.electricity.bill_system.billing.dto.BillEnquiryResponse
import com.electricity.bill_system.billing.service.BillService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.time.LocalDate
import java.time.LocalDateTime

@WebMvcTest(BillController::class)
class BillControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockkBean
    private lateinit var billService: BillService

    @MockkBean
    private lateinit var billRepository: BillRepository

    @MockkBean
    private lateinit var userRepository: UserRepository

    @MockkBean
    private lateinit var complaintRepository: ComplaintRepository

    @MockkBean
    private lateinit var paymentRepository: PaymentRepository

    @Test
    fun `should create bill and return 201 CREATED with success response`() {
        // Arrange
        val request = BillCreateRequest(
            uniqueServiceNumber = "USN123456",
            consumerNumber = "CN789012",
            serviceNumber = "SN345678",
            eroName = "East Region Office",
            address = "456 Oak Avenue",
            currentMonthBill = 500.00,
            billDate = LocalDate.of(2024, 1, 15),
            arrears = 100.00,
            arrearsAsOnDate = LocalDate.of(2023, 12, 31),
            totalAmount = 600.00,
            dueDate = LocalDate.of(2024, 2, 15),
            lastMonthPaidDate = LocalDate.of(2023, 12, 20),
            amountPaidForCurrentMonth = 0.00,
            status = "UNPAID",
            userId = 1L
        )

        val response = BillCreateResponse(
            id = 1L,
            uniqueServiceNumber = "USN123456",
            consumerNumber = "CN789012",
            totalAmount = 600.00,
            status = "UNPAID",
            createdAt = LocalDateTime.now(),
            message = "Bill created successfully"
        )

        every { billService.createBill(request) } returns response

        // Act & Assert
        mockMvc.post("/api/bills") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.success") { value(true) }
            jsonPath("$.data.id") { value(1) }
            jsonPath("$.data.uniqueServiceNumber") { value("USN123456") }
            jsonPath("$.data.consumerNumber") { value("CN789012") }
            jsonPath("$.data.totalAmount") { value(600.00) }
            jsonPath("$.data.status") { value("UNPAID") }
            jsonPath("$.data.message") { value("Bill created successfully") }
            jsonPath("$.data.createdAt") { exists() }
        }

        verify(exactly = 1) { billService.createBill(request) }
    }

    @Test
    fun `should enquire bill by unique service number and return 200 OK`() {
        // Arrange
        val uniqueServiceNumber = "USN123456"
        val response = BillEnquiryResponse(
            consumerNumber = "CN789012",
            uniqueServiceNumber = "USN123456",
            eroName = "East Region Office",
            serviceNumber = "SN345678",
            address = "456 Oak Avenue",
            currentMonthBill = 500.00,
            billDate = LocalDate.of(2024, 1, 15),
            arrears = 100.00,
            arrearsAsOnDate = LocalDate.of(2023, 12, 31),
            totalAmount = 600.00,
            dueDate = LocalDate.of(2024, 2, 15),
            lastMonthPaidDate = LocalDate.of(2023, 12, 20),
            amountPaidForCurrentMonth = 0.00,
            status = "UNPAID"
        )

        every { billService.getBillByUniqueServiceNumber(uniqueServiceNumber) } returns response

        // Act & Assert
        mockMvc.get("/api/bills/{uniqueServiceNumber}", uniqueServiceNumber)
            .andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("$.success") { value(true) }
                jsonPath("$.data.uniqueServiceNumber") { value("USN123456") }
                jsonPath("$.data.consumerNumber") { value("CN789012") }
                jsonPath("$.data.eroName") { value("East Region Office") }
                jsonPath("$.data.serviceNumber") { value("SN345678") }
                jsonPath("$.data.address") { value("456 Oak Avenue") }
                jsonPath("$.data.currentMonthBill") { value(500.00) }
                jsonPath("$.data.arrears") { value(100.00) }
                jsonPath("$.data.totalAmount") { value(600.00) }
                jsonPath("$.data.status") { value("UNPAID") }
            }

        verify(exactly = 1) { billService.getBillByUniqueServiceNumber(uniqueServiceNumber) }
    }
}