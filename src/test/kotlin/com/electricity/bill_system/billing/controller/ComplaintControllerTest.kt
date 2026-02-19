package com.electricity.bill_system.billing.controller

import com.electricity.bill_system.billing.dto.ComplaintDetailsResponse
import com.electricity.bill_system.billing.dto.ComplaintListResponse
import com.electricity.bill_system.billing.dto.ComplaintRequest
import com.electricity.bill_system.billing.dto.ComplaintResponse
import com.electricity.bill_system.billing.repository.BillRepository
import com.electricity.bill_system.billing.repository.PaymentRepository
import com.electricity.bill_system.billing.repository.UserRepository
import com.electricity.bill_system.billing.service.ComplaintService
import com.electricity.bill_system.billing.service.FileStorageService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.verify
import org.mockito.kotlin.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.multipart
import java.time.LocalDateTime
import kotlin.test.Test

@WebMvcTest(
    controllers = [ComplaintController::class],
    excludeAutoConfiguration = [
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration::class,
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration::class,
        org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration::class
    ]
)
class ComplaintControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockkBean
    private lateinit var billRepository: BillRepository

    @MockkBean
    private lateinit var userRepository: UserRepository

    @MockkBean
    private lateinit var paymentRepository: PaymentRepository  // FIXED: Added @MockkBean annotation

    @MockkBean
    private lateinit var complaintService: ComplaintService

    @MockkBean
    private lateinit var fileStorageService: FileStorageService

    @Test
    fun `should register complaint successfully with document and return 200 OK`() {
        // Arrange
        val document = MockMultipartFile(
            "document",
            "complaint.pdf",
            "application/pdf",
            "test content".toByteArray()
        )

        val expectedRequest = ComplaintRequest(
            uniqueServiceNumber = "USN123456",
            category = "Billing Issue",
            subCategory = "Incorrect Amount",
            email = "john@example.com",
            mobileNumber = "1234567890"
        )

        val response = ComplaintResponse(
            success = true,
            message = "Complaint registered successfully",
            complaintNumber = "CMP-ABC1234567",
            complaintId = 1L
        )

        every { complaintService.registerComplaint(expectedRequest, document) } returns response

        // Act & Assert
        mockMvc.multipart("/api/complaint/register") {
            file(document)
            param("uniqueServiceNumber", "USN123456")
            param("category", "Billing Issue")
            param("subCategory", "Incorrect Amount")
            param("email", "john@example.com")
            param("mobileNumber", "1234567890")
        }.andExpect {
            status { isOk() }
            jsonPath("$.success") { value(true) }
            jsonPath("$.message") { value("Complaint registered successfully") }
            jsonPath("$.complaintNumber") { value("CMP-ABC1234567") }
            jsonPath("$.complaintId") { value(1) }
        }

        verify(exactly = 1) { complaintService.registerComplaint(expectedRequest, document) }
    }

    @Test
    fun `should register complaint successfully without document and return 200 OK`() {
        // Arrange
        val expectedRequest = ComplaintRequest(
            uniqueServiceNumber = "USN123456",
            category = "Service Issue",
            subCategory = "Power Outage",
            email = "jane@example.com",
            mobileNumber = "0987654321"
        )

        val response = ComplaintResponse(
            success = true,
            message = "Complaint registered successfully",
            complaintNumber = "CMP-XYZ9876543",
            complaintId = 2L
        )

        every { complaintService.registerComplaint(expectedRequest, null) } returns response

        // Act & Assert
        mockMvc.multipart("/api/complaint/register") {
            param("uniqueServiceNumber", "USN123456")
            param("category", "Service Issue")
            param("subCategory", "Power Outage")
            param("email", "jane@example.com")
            param("mobileNumber", "0987654321")
        }.andExpect {
            status { isOk() }
            jsonPath("$.success") { value(true) }
            jsonPath("$.message") { value("Complaint registered successfully") }
            jsonPath("$.complaintNumber") { value("CMP-XYZ9876543") }
            jsonPath("$.complaintId") { value(2) }
        }

        verify(exactly = 1) { complaintService.registerComplaint(expectedRequest, null) }
    }

    @Test
    fun `should return 400 BAD REQUEST when bill not found`() {
        // Arrange
        val expectedRequest = ComplaintRequest(
            uniqueServiceNumber = "USN999999",
            category = "Billing Issue",
            subCategory = "Incorrect Amount",
            email = "test@example.com",
            mobileNumber = "1234567890"
        )

        every { complaintService.registerComplaint(expectedRequest, null) } throws
                RuntimeException("Bill not found with USN: USN999999")

        // Act & Assert
        mockMvc.multipart("/api/complaint/register") {
            param("uniqueServiceNumber", "USN999999")
            param("category", "Billing Issue")
            param("subCategory", "Incorrect Amount")
            param("email", "test@example.com")
            param("mobileNumber", "1234567890")
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.success") { value(false) }
            jsonPath("$.message") { value("Bill not found with USN: USN999999") }
        }

        verify(exactly = 1) { complaintService.registerComplaint(expectedRequest, null) }
    }

    @Test
    fun `should retrieve complaints by USN successfully with single complaint`() {
        // Arrange
        val usn = "USN123456"
        val complaintDetails = ComplaintDetailsResponse(
            complaintId = 1L,
            complaintNumber = "CMP-ABC1234567",
            category = "Billing Issue",
            subCategory = "Incorrect Amount",
            email = "john@example.com",
            mobileNumber = "1234567890",
            documentPath = "/uploads/complaint.pdf",
            status = "OPEN",
            createdAt = LocalDateTime.now()
        )

        val response = ComplaintListResponse(
            success = true,
            message = "Complaints retrieved successfully",
            uniqueServiceNumber = usn,
            totalComplaints = 1,
            complaints = listOf(complaintDetails)
        )

        every { complaintService.getComplaintsByUSN(usn) } returns response

        // Act & Assert
        mockMvc.get("/api/complaint/usn/$usn") {
            contentType = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            jsonPath("$.success") { value(true) }
            jsonPath("$.message") { value("Complaints retrieved successfully") }
            jsonPath("$.uniqueServiceNumber") { value(usn) }
            jsonPath("$.totalComplaints") { value(1) }
            jsonPath("$.complaints[0].complaintId") { value(1) }
            jsonPath("$.complaints[0].complaintNumber") { value("CMP-ABC1234567") }
            jsonPath("$.complaints[0].category") { value("Billing Issue") }
            jsonPath("$.complaints[0].subCategory") { value("Incorrect Amount") }
            jsonPath("$.complaints[0].email") { value("john@example.com") }
            jsonPath("$.complaints[0].mobileNumber") { value("1234567890") }
            jsonPath("$.complaints[0].documentPath") { value("/uploads/complaint.pdf") }
            jsonPath("$.complaints[0].status") { value("OPEN") }
        }

        verify(exactly = 1) { complaintService.getComplaintsByUSN(usn) }
    }


}