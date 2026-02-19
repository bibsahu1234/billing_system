package com.electricity.bill_system.billing.service

import com.electricity.bill_system.billing.dto.ComplaintRequest
import com.electricity.bill_system.billing.entity.Bill
import com.electricity.bill_system.billing.entity.Complaint
import com.electricity.bill_system.billing.entity.User
import com.electricity.bill_system.billing.repository.BillRepository
import com.electricity.bill_system.billing.repository.ComplaintRepository
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.slot
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.verify
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.mock.web.MockMultipartFile
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.test.Test

@ExtendWith(MockKExtension::class)
class ComplaintServiceTest {

    @MockK
    private lateinit var complaintRepository: ComplaintRepository

    @MockK
    private lateinit var billRepository: BillRepository

    @MockK
    private lateinit var fileStorageService: FileStorageService

    @InjectMockKs
    private lateinit var complaintService: ComplaintService

    private lateinit var mockUser: User
    private lateinit var mockBill: Bill
    private lateinit var validComplaintRequest: ComplaintRequest

    @BeforeEach
    fun setup() {
        // Setup mock user
        mockUser = User(
            id = 1L,
            username = "john_doe",
            name = "John Doe",
            mobileNumber = "1234567890",
            email = "john@example.com",
            address = "123 Main St",
            password = "SecurePass123",
            hintQuestion = "Pet's name?",
            hintAnswer = "Fluffy",
            createdAt = LocalDateTime.now()
        )

        // Setup mock bill
        mockBill = Bill(
            id = 1L,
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
            lastMonthPaidDate = null,
            amountPaidForCurrentMonth = 0.00,
            status = "UNPAID",
            createdAt = LocalDateTime.now(),
            user = mockUser,
            payment = null,
            complaint = null
        )

        // Setup valid complaint request
        validComplaintRequest = ComplaintRequest(
            uniqueServiceNumber = "USN123456",
            category = "Billing Issue",
            subCategory = "Incorrect Amount",
            email = "john@example.com",
            mobileNumber = "1234567890"
        )
    }

    @Test
    fun `should register complaint successfully with document`() {
        // Arrange
        val document = MockMultipartFile(
            "document",
            "complaint.pdf",
            "application/pdf",
            "test content".toByteArray()
        )
        val documentPath = "/uploads/complaint_123.pdf"

        val complaintSlot = slot<Complaint>()
        val billSlot = slot<Bill>()

        every { billRepository.existsByUniqueServiceNumber("USN123456") } returns true
        every { billRepository.findByUniqueServiceNumber("USN123456") } returns mockBill
        every { complaintRepository.existsByBillId(1L) } returns false
        every { fileStorageService.storeFile(document) } returns documentPath

        every { complaintRepository.save(capture(complaintSlot)) } answers {
            val complaint = complaintSlot.captured
            complaint.id = 1L  // Simulate database ID assignment
            complaint
        }

        every { billRepository.save(capture(billSlot)) } answers { billSlot.captured }

        // Act
        val response = complaintService.registerComplaint(validComplaintRequest, document)

        // Assert
        assertThat(response.success).isTrue()
        assertThat(response.message).isEqualTo("Complaint registered successfully")
        assertThat(response.complaintNumber).startsWith("CMP-")
        assertThat(response.complaintId).isEqualTo(1L)

        // Verify complaint details
        val savedComplaint = complaintSlot.captured
        assertThat(savedComplaint.category).isEqualTo("Billing Issue")
        assertThat(savedComplaint.subCategory).isEqualTo("Incorrect Amount")
        assertThat(savedComplaint.email).isEqualTo("john@example.com")
        assertThat(savedComplaint.mobileNumber).isEqualTo("1234567890")
        assertThat(savedComplaint.documentPath).isEqualTo(documentPath)
        assertThat(savedComplaint.status).isEqualTo("OPEN")
        assertThat(savedComplaint.bill).isEqualTo(mockBill)

        // Verify bill was updated
        val savedBill = billSlot.captured
        assertThat(savedBill.complaint).isNotNull()

        verify(exactly = 1) { billRepository.existsByUniqueServiceNumber("USN123456") }
        verify(exactly = 1) { billRepository.findByUniqueServiceNumber("USN123456") }
        verify(exactly = 1) { complaintRepository.existsByBillId(1L) }
        verify(exactly = 1) { fileStorageService.storeFile(document) }
        verify(exactly = 1) { complaintRepository.save(any()) }
        verify(exactly = 1) { billRepository.save(any()) }
    }

    @Test
    fun `should retrieve complaints by USN successfully with single complaint`() {
        // Arrange
        val usn = "USN123456"
        val complaint = Complaint(
            id = 1L,
            complaintNumber = "CMP-ABC1234567",
            category = "Billing Issue",
            subCategory = "Incorrect Amount",
            email = "john@example.com",
            mobileNumber = "1234567890",
            documentPath = "/uploads/complaint.pdf",
            status = "OPEN",
            createdAt = LocalDateTime.now(),
            bill = mockBill
        )

        every { billRepository.existsByUniqueServiceNumber(usn) } returns true
        every { complaintRepository.findComplaintsByUniqueServiceNumber(usn) } returns listOf(complaint)

        // Act
        val response = complaintService.getComplaintsByUSN(usn)

        // Assert
        assertThat(response.success).isTrue()
        assertThat(response.message).isEqualTo("Complaints retrieved successfully")
        assertThat(response.uniqueServiceNumber).isEqualTo(usn)
        assertThat(response.totalComplaints).isEqualTo(1)
        assertThat(response.complaints).hasSize(1)

        val complaintDetails = response.complaints?.first()
        assertThat(complaintDetails?.complaintId).isEqualTo(1L)
        assertThat(complaintDetails?.complaintNumber).isEqualTo("CMP-ABC1234567")
        assertThat(complaintDetails?.category).isEqualTo("Billing Issue")
        assertThat(complaintDetails?.subCategory).isEqualTo("Incorrect Amount")
        assertThat(complaintDetails?.email).isEqualTo("john@example.com")
        assertThat(complaintDetails?.mobileNumber).isEqualTo("1234567890")
        assertThat(complaintDetails?.documentPath).isEqualTo("/uploads/complaint.pdf")
        assertThat(complaintDetails?.status).isEqualTo("OPEN")

        verify(exactly = 1) { billRepository.existsByUniqueServiceNumber(usn) }
        verify(exactly = 1) { complaintRepository.findComplaintsByUniqueServiceNumber(usn) }
    }
}