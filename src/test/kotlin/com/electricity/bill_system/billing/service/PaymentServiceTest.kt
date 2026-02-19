package com.electricity.bill_system.billing.service

import com.electricity.bill_system.billing.dto.PaymentRequest
import com.electricity.bill_system.billing.entity.Bill
import com.electricity.bill_system.billing.entity.Payment
import com.electricity.bill_system.billing.entity.User
import com.electricity.bill_system.billing.repository.BillRepository
import com.electricity.bill_system.billing.repository.PaymentRepository
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.slot
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.verify
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Optional
import kotlin.test.Test

@ExtendWith(MockKExtension::class)
class PaymentServiceTest {

    @MockK
    private lateinit var paymentRepository: PaymentRepository

    @MockK
    private lateinit var billRepository: BillRepository

    @InjectMockKs
    private lateinit var paymentService: PaymentService

    private lateinit var mockUser: User
    private lateinit var mockBill: Bill
    private lateinit var validPaymentRequest: PaymentRequest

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

        // Setup unpaid bill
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
            payment = null
        )

        // Setup valid payment request
        validPaymentRequest = PaymentRequest(
            billId = 1L,
            amount = 600.00,
            paymentMethod = "CARD",
            cardNumber = "4111111111111111",
            nameOnCard = "John Doe",
            expirationDate  = "12/25",
            cvv = "123"
        )
    }

    @Test
    fun `should process payment successfully for valid request`() {
        // Arrange
        val billSlot = slot<Bill>()
        every { billRepository.findById(1L) } returns Optional.of(mockBill)

        // Mock save to directly set ID on payment
        every { billRepository.save(capture(billSlot)) } answers {
            val bill = billSlot.captured
            bill.payment?.id = 1L  // ← This only works if id is 'var'
            bill
        }

        // Act
        val response = paymentService.processPayment(validPaymentRequest)

        // Assert
        assertThat(response.success).isTrue()
        assertThat(response.message).isEqualTo("Payment successful")
        assertThat(response.amount).isEqualTo(600.00)
        assertThat(response.status).isEqualTo("SUCCESS")
        assertThat(response.transactionId).startsWith("TXN-")
        assertThat(response.paymentId).isEqualTo(1L)

        verify(exactly = 1) { billRepository.findById(1L) }
        verify(exactly = 1) { billRepository.save(any()) }
    }

    @Test
    fun `should throw exception when bill not found`() {
        // Arrange
        every { billRepository.findById(1L) } returns Optional.empty()

        // Act & Assert
        val exception = assertThrows<RuntimeException> {
            paymentService.processPayment(validPaymentRequest)
        }

        assertThat(exception.message).isEqualTo("Bill not found")
        verify(exactly = 1) { billRepository.findById(1L) }
        verify(exactly = 0) { billRepository.save(any()) }
    }

    @Test
    fun `should throw exception when bill already paid`() {
        // Arrange
        val paidPayment = Payment(
            id = 1L,
            transactionId = "TXN-EXISTING",
            amount = 600.00,
            paymentMethod = "CARD",
            cardType = "VISA",
            cardLastFourDigits = "1111",
            cardHolderName = "John Doe",
            status = "SUCCESS",
            paymentDate = LocalDateTime.now(),
            remarks = "Already paid",
            bill = mockBill
        )
        mockBill.payment = paidPayment

        every { billRepository.findById(1L) } returns Optional.of(mockBill)

        // Act & Assert
        val exception = assertThrows<RuntimeException> {
            paymentService.processPayment(validPaymentRequest)
        }

        assertThat(exception.message).isEqualTo("Bill already paid")
        verify(exactly = 1) { billRepository.findById(1L) }
        verify(exactly = 0) { billRepository.save(any()) }
    }

    @Test
    fun `should throw exception when amount does not match bill total`() {
        // Arrange
        every { billRepository.findById(1L) } returns Optional.of(mockBill)
        val wrongAmountRequest = validPaymentRequest.copy(amount = 500.00)

        // Act & Assert
        val exception = assertThrows<RuntimeException> {
            paymentService.processPayment(wrongAmountRequest)
        }

        assertThat(exception.message).isEqualTo("Amount does not match bill total")
        verify(exactly = 1) { billRepository.findById(1L) }
        verify(exactly = 0) { billRepository.save(any()) }
    }

    @Test
    fun `should throw exception for invalid card number length`() {
        // Arrange
        every { billRepository.findById(1L) } returns Optional.of(mockBill)
        val invalidRequest = validPaymentRequest.copy(cardNumber = "123")

        // Act & Assert
        val exception = assertThrows<RuntimeException> {
            paymentService.processPayment(invalidRequest)
        }

        assertThat(exception.message).isEqualTo("Invalid card number length")
        verify(exactly = 1) { billRepository.findById(1L) }
        verify(exactly = 0) { billRepository.save(any()) }
    }

    @Test
    fun `should retrieve bill details by transaction ID successfully`() {
        // Arrange
        val transactionId = "TXN-ABC123"

        val payment = Payment(
            id = 1L,
            transactionId = transactionId,
            amount = 600.00,
            paymentMethod = "CARD",
            cardType = "VISA",
            cardLastFourDigits = "1111",
            cardHolderName = "John Doe",
            status = "SUCCESS",
            paymentDate = LocalDateTime.of(2024, 1, 20, 15, 30, 45),
            remarks = "Payment completed",
            bill = mockBill
        )

        mockBill.id = 1L
        mockBill.payment = payment
        mockBill.status = "PAID"

        every { billRepository.findByPaymentTransactionId(transactionId) } returns Optional.of(mockBill)

        // Act
        val response = paymentService.getBillDetailsByTransactionId(transactionId)

        // Assert
        assertThat(response.success).isTrue()
        assertThat(response.message).isEqualTo("Bill details retrieved successfully")
        assertThat(response.billDetails).isNotNull()

        // Verify bill info
        response.billDetails?.let { billInfo ->
            assertThat(billInfo.billId).isEqualTo(1L)
            assertThat(billInfo.uniqueServiceNumber).isEqualTo("USN123456")
            assertThat(billInfo.consumerNumber).isEqualTo("CN789012")
            assertThat(billInfo.serviceNumber).isEqualTo("SN345678")
            assertThat(billInfo.eroName).isEqualTo("East Region Office")
            assertThat(billInfo.address).isEqualTo("456 Oak Avenue")
            assertThat(billInfo.currentMonthBill).isEqualTo(500.00)
            assertThat(billInfo.billDate).isEqualTo("15-01-2024")
            assertThat(billInfo.arrears).isEqualTo(100.00)
            assertThat(billInfo.totalAmount).isEqualTo(600.00)
            assertThat(billInfo.dueDate).isEqualTo("15-02-2024")
            assertThat(billInfo.billStatus).isEqualTo("PAID")

            // Verify payment info
            assertThat(billInfo.paymentDetails).isNotNull()
            billInfo.paymentDetails?.let { paymentInfo ->
                assertThat(paymentInfo.paymentId).isEqualTo(1L)
                assertThat(paymentInfo.transactionId).isEqualTo(transactionId)
                assertThat(paymentInfo.amount).isEqualTo(600.00)
                assertThat(paymentInfo.paymentMethod).isEqualTo("CARD")
                assertThat(paymentInfo.cardType).isEqualTo("VISA")
                assertThat(paymentInfo.cardHolderName).isEqualTo("John Doe")
                assertThat(paymentInfo.cardLastFourDigits).isEqualTo("1111")
                assertThat(paymentInfo.paymentStatus).isEqualTo("SUCCESS")
                assertThat(paymentInfo.paymentDate).isEqualTo("20-01-2024 15:30:45")
            }
        }

        verify(exactly = 1) { billRepository.findByPaymentTransactionId(transactionId) }
    }
}

