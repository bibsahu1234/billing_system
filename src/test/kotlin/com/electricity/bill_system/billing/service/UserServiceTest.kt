package com.electricity.bill_system.billing.service

import com.electricity.bill_system.billing.dto.RegistrationRequest
import com.electricity.bill_system.billing.entity.User
import com.electricity.bill_system.billing.exception.EmailAlreadyExistsException
import com.electricity.bill_system.billing.exception.EmailMismatchException
import com.electricity.bill_system.billing.repository.UserRepository
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import java.time.LocalDateTime
import kotlin.test.Test

@ExtendWith(MockKExtension::class)
class UserServiceTest {

    @MockK
    private lateinit var userRepository: UserRepository

    @InjectMockKs
    private lateinit var userService: UserService

    private lateinit var validRequest: RegistrationRequest
    private lateinit var mockUser: User

    @BeforeEach
    fun setup() {
        // Set up test data that can be reused across tests
        validRequest = RegistrationRequest(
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

        mockUser = User(
            id = 1L,
            username = "john_doe",
            name = "John Doe",
            mobileNumber = "1234567890",
            email = "john@example.com",
            address = "123 Main St",
            password = "SecurePass123",
            hintQuestion = "What is your pet's name?",
            hintAnswer = "Fluffy",
            createdAt = LocalDateTime.now()
        )
    }

    @Test
    fun `should register user successfully when all validations pass`() {
        // Arrange
        every {
            userRepository.existsByEmail(validRequest.email)
        } returns false
        every {
            userRepository.save(any<User>())
        } returns mockUser

        // Act
        val response = userService.registerUser(validRequest)

        // Assert
        assertThat(response.id).isEqualTo(1L)
        assertThat(response.username).isEqualTo("john_doe")
        assertThat(response.name).isEqualTo("John Doe")
        assertThat(response.email).isEqualTo("john@example.com")
        assertThat(response.mobileNumber).isEqualTo("1234567890")
        assertThat(response.address).isEqualTo("123 Main St")
        assertThat(response.message).isEqualTo("User registered successfully")
        assertThat(response.createdAt).isNotNull()

        // Verify interactions
        verify(exactly = 1) { userRepository.existsByEmail(validRequest.email) }
        verify(exactly = 1) { userRepository.save(any<User>()) }
    }

    @Test
    fun `should throw EmailMismatchException when email and confirmEmail do not match`() {
        // Arrange
        val requestWithMismatch = validRequest.copy(
            confirmEmail = "different@example.com"
        )

        // Act & Assert
        val exception = assertThrows<EmailMismatchException> {
            userService.registerUser(requestWithMismatch)
        }

        // Verify repository was never called since validation fails early
        verify(exactly = 0) { userRepository.existsByEmail(any()) }
        verify(exactly = 0) { userRepository.save(any<User>()) }
    }

    @Test
    fun `should throw EmailAlreadyExistsException when email is already registered`() {
        // Arrange
        every { userRepository.existsByEmail(validRequest.email) } returns true

        // Act & Assert
        val exception = assertThrows<EmailAlreadyExistsException> {
            userService.registerUser(validRequest)
        }

        assertThat(exception.message).contains(validRequest.email)

        // Verify that save was never called
        verify(exactly = 1) { userRepository.existsByEmail(validRequest.email) }
        verify(exactly = 0) { userRepository.save(any<User>()) }
    }


    @Test
    fun `should handle multiple users with different emails`() {
        // Arrange
        val request1 = validRequest
        val request2 = validRequest.copy(
            username = "jane_smith",
            email = "jane@example.com",
            confirmEmail = "jane@example.com"
        )

        every { userRepository.existsByEmail("john@example.com") } returns false
        every { userRepository.existsByEmail("jane@example.com") } returns false
        every { userRepository.save(any<User>()) } returns mockUser

        // Act
        userService.registerUser(request1)
        userService.registerUser(request2)

        // Assert
        verify(exactly = 1) { userRepository.existsByEmail("john@example.com") }
        verify(exactly = 1) { userRepository.existsByEmail("jane@example.com") }
        verify(exactly = 2) { userRepository.save(any<User>()) }
    }

}