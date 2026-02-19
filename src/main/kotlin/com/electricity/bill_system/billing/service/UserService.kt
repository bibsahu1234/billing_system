package com.electricity.bill_system.billing.service

import com.electricity.bill_system.billing.exception.EmailAlreadyExistsException
import com.electricity.bill_system.billing.dto.RegistrationRequest
import com.electricity.bill_system.billing.dto.RegistrationResponse
import com.electricity.bill_system.billing.entity.User
import com.electricity.bill_system.billing.exception.EmailMismatchException
import com.electricity.bill_system.billing.repository.UserRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.LocalDateTime
@Service
class UserService(
    private val userRepository: UserRepository
) {

    @Transactional
    fun registerUser(request: RegistrationRequest): RegistrationResponse {

        if (request.email != request.confirmEmail) {
            throw EmailMismatchException()
        }

        if (userRepository.existsByEmail(request.email)) {
            throw EmailAlreadyExistsException(request.email)
        }

        val user = User(
            username = request.username,
            name = request.name,
            mobileNumber = request.mobileNumber,
            email = request.email,
            address = request.address,
            password = request.password,
            hintQuestion = request.hintQuestion,
            hintAnswer = request.hintAnswer,
            createdAt = LocalDateTime.now()
        )

        val savedUser = userRepository.save(user)

        return RegistrationResponse(
            id = savedUser.id!!,
            username = savedUser.username,
            name = savedUser.name,
            email = savedUser.email,
            mobileNumber = savedUser.mobileNumber,
            address = savedUser.address,
            createdAt = savedUser.createdAt,
            message = "User registered successfully"
        )
    }
}