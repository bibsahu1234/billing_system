package com.electricity.bill_system.billing.controller

import com.electricity.bill_system.billing.dto.RegistrationRequest
import com.electricity.bill_system.billing.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = ["*"])
class UserController(
    private val userService: UserService
) {

    @PostMapping("/register")
    fun registerUser(@RequestBody request: RegistrationRequest): ResponseEntity<Map<String, Any>> {

        val response = userService.registerUser(request)

        val result = mapOf(
            "success" to true,
            "data" to response
        )

        return ResponseEntity.status(HttpStatus.CREATED).body(result)
    }
}