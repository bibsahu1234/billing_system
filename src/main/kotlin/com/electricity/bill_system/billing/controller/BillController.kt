package com.electricity.bill_system.billing.controller

import com.electricity.bill_system.billing.dto.BillCreateRequest
import com.electricity.bill_system.billing.service.BillService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/bills")
@CrossOrigin(origins = ["*"])
class BillController(
    private val billService: BillService
) {

    @PostMapping
    fun createBill(@RequestBody request: BillCreateRequest): ResponseEntity<Map<String, Any>> {

        val response = billService.createBill(request)

        val result = mapOf(
            "success" to true,
            "data" to response
        )

        return ResponseEntity.status(HttpStatus.CREATED).body(result)
    }

    @GetMapping("/{uniqueServiceNumber}")
    fun enquireBill(@PathVariable uniqueServiceNumber: String): ResponseEntity<Map<String, Any>> {

        val response = billService.getBillByUniqueServiceNumber(uniqueServiceNumber)

        val result = mapOf(
            "success" to true,
            "data" to response
        )

        return ResponseEntity.ok(result)
    }
}