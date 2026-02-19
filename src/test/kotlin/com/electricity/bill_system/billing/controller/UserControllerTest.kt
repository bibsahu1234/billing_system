package com.electricity.bill_system.billing.controller

import com.electricity.bill_system.billing.dto.RegistrationRequest
import com.electricity.bill_system.billing.dto.RegistrationResponse
import com.electricity.bill_system.billing.repository.BillRepository
import com.electricity.bill_system.billing.repository.ComplaintRepository
import com.electricity.bill_system.billing.repository.PaymentRepository
import com.electricity.bill_system.billing.repository.UserRepository
import com.electricity.bill_system.billing.service.UserService
import com.fasterxml.jackson.databind.ObjectMapper
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.post
import java.time.LocalDateTime
import kotlin.test.Test

@WebMvcTest(UserController::class)
class UserControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockkBean
    private lateinit var userService: UserService

    @MockkBean
    private lateinit var billRepository: BillRepository

    @MockkBean
    private lateinit var userRepository: UserRepository

    @MockkBean
    private lateinit var complaintRepository: ComplaintRepository

    @MockkBean
    private lateinit var paymentRepository: PaymentRepository

    @Test
    fun `should register user and return 201 CREATED with success response`() {
        // Arrange
        val request = RegistrationRequest(
            username = "john_doe",
            name = "John Doe",
            mobileNumber = "1234567890",
            email = "john@example.com",
            confirmEmail = "john@example.com",
            address = "123 Main St",
            password = "SecurePass123",
            hintQuestion = "What is your pet's name?",
            hintAnswer = "Fluffy"
        )

        val response = RegistrationResponse(
            id = 1L,
            username = "john_doe",
            name = "John Doe",
            email = "john@example.com",
            mobileNumber = "1234567890",
            address = "123 Main St",
            createdAt = LocalDateTime.now(),
            message = "User registered successfully"
        )

        every { userService.registerUser(request) } returns response

        // Act & Assert
        mockMvc.post("/api/users/register") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.success") { value(true) }
            jsonPath("$.data.id") { value(1) }
            jsonPath("$.data.username") { value("john_doe") }
            jsonPath("$.data.name") { value("John Doe") }
            jsonPath("$.data.email") { value("john@example.com") }
            jsonPath("$.data.mobileNumber") { value("1234567890") }
            jsonPath("$.data.address") { value("123 Main St") }
            jsonPath("$.data.message") { value("User registered successfully") }
            jsonPath("$.data.createdAt") { exists() }
        }

        verify(exactly = 1) { userService.registerUser(request) }
    }

}