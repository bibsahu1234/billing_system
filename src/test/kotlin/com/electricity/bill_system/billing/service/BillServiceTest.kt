package com.electricity.bill_system.billing.service

import com.electricity.bill_system.billing.dto.BillCreateRequest
import com.electricity.bill_system.billing.entity.Bill
import com.electricity.bill_system.billing.entity.User
import com.electricity.bill_system.billing.repository.BillRepository
import com.electricity.bill_system.billing.repository.UserRepository
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.extension.ExtendWith
import java.util.*  // ← Add this for Optional
import java.time.LocalDate
import java.math.BigDecimal        // ← ADD THIS LINE
import java.time.LocalDateTime
import kotlin.test.Test


@ExtendWith(MockKExtension::class)
class BillServiceTest {

    @MockK
    private lateinit var billRepository: BillRepository

    @MockK
    private lateinit var userRepository: UserRepository

    @InjectMockKs
    private lateinit var billService: BillService

    private lateinit var validBillRequest: BillCreateRequest
    private lateinit var mockUser: User
    private lateinit var mockBill: Bill

    @BeforeEach
    fun setup() {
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

        validBillRequest = BillCreateRequest(
            uniqueServiceNumber = "USN123456",
            consumerNumber = "CN789012",
            serviceNumber = "SN345678",
            eroName = "East Region Office",
            address = "456 Oak Avenue",
            currentMonthBill = 500.00,          // ← Changed to Double
            billDate = LocalDate.of(2024, 1, 15),
            arrears = 100.00,                   // ← Changed to Double
            arrearsAsOnDate = LocalDate.of(2023, 12, 31),
            totalAmount = 600.00,               // ← Changed to Double
            dueDate = LocalDate.of(2024, 2, 15),
            lastMonthPaidDate = LocalDate.of(2023, 12, 20),
            amountPaidForCurrentMonth = 0.00,   // ← Changed to Double
            status = "UNPAID",
            userId = 1L
        )

        mockBill = Bill(
            id = 1L,
            uniqueServiceNumber = "USN123456",
            consumerNumber = "CN789012",
            serviceNumber = "SN345678",
            eroName = "East Region Office",
            address = "456 Oak Avenue",
            currentMonthBill = 500.00,          // ← Changed to Double
            billDate = LocalDate.of(2024, 1, 15),
            arrears = 100.00,                   // ← Changed to Double
            arrearsAsOnDate = LocalDate.of(2023, 12, 31),
            totalAmount = 600.00,               // ← Changed to Double
            dueDate = LocalDate.of(2024, 2, 15),
            lastMonthPaidDate = LocalDate.of(2023, 12, 20),
            amountPaidForCurrentMonth = 0.00,   // ← Changed to Double
            status = "UNPAID",
            createdAt = LocalDateTime.now(),
            user = mockUser
        )
    }

    @Test
    fun `should create bill successfully when all validations pass`() {
        // Arrange
        every { billRepository.existsByUniqueServiceNumber(validBillRequest.uniqueServiceNumber) } returns false
        every { userRepository.findById(validBillRequest.userId) } returns Optional.of(mockUser)
        every { billRepository.save(any<Bill>()) } returns mockBill

        // Act
        val response = billService.createBill(validBillRequest)

        // Assert
        assertThat(response.id).isEqualTo(1L)
        assertThat(response.uniqueServiceNumber).isEqualTo("USN123456")
        assertThat(response.consumerNumber).isEqualTo("CN789012")
        assertThat(response.totalAmount).isEqualTo(600.00)  // ← Compare as Double
        assertThat(response.status).isEqualTo("UNPAID")
        assertThat(response.message).isEqualTo("Bill created successfully")
        assertThat(response.createdAt).isNotNull()

        verify(exactly = 1) { billRepository.existsByUniqueServiceNumber(validBillRequest.uniqueServiceNumber) }
        verify(exactly = 1) { userRepository.findById(validBillRequest.userId) }
        verify(exactly = 1) { billRepository.save(any<Bill>()) }
    }

    @Test
    fun `should get bill by unique service number successfully`() {
        // Arrange
        val uniqueServiceNumber = "USN123456"
        every { billRepository.findByUniqueServiceNumber(uniqueServiceNumber) } returns mockBill

        // Act
        val response = billService.getBillByUniqueServiceNumber(uniqueServiceNumber)

        // Assert
        assertThat(response.uniqueServiceNumber).isEqualTo("USN123456")
        assertThat(response.consumerNumber).isEqualTo("CN789012")
        assertThat(response.serviceNumber).isEqualTo("SN345678")
        assertThat(response.eroName).isEqualTo("East Region Office")
        assertThat(response.address).isEqualTo("456 Oak Avenue")
        assertThat(response.currentMonthBill).isEqualByComparingTo(500.00)
        assertThat(response.arrears).isEqualByComparingTo(100.00)
        assertThat(response.totalAmount).isEqualByComparingTo(600.00)
        assertThat(response.status).isEqualTo("UNPAID")

        verify(exactly = 1) { billRepository.findByUniqueServiceNumber(uniqueServiceNumber) }
    }

}