package com.electricity.bill_system.billing.controller

import com.electricity.bill_system.billing.dto.ComplaintListResponse
import com.electricity.bill_system.billing.dto.ComplaintRequest
import com.electricity.bill_system.billing.dto.ComplaintResponse
import com.electricity.bill_system.billing.service.ComplaintService
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/complaint")
class ComplaintController(
    private val complaintService: ComplaintService
) {

    @PostMapping("/register", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun registerComplaint(
        @RequestParam("uniqueServiceNumber") uniqueServiceNumber: String,
        @RequestParam("category") category: String,
        @RequestParam("subCategory") subCategory: String,
        @RequestParam("email") email: String,
        @RequestParam("mobileNumber") mobileNumber: String,
        @RequestParam("document", required = false) document: MultipartFile?
    ): ResponseEntity<ComplaintResponse> {

        return try {
            val request = ComplaintRequest(
                uniqueServiceNumber = uniqueServiceNumber,
                category = category,
                subCategory = subCategory,
                email = email,
                mobileNumber = mobileNumber
            )

            val response = complaintService.registerComplaint(request, document)
            ResponseEntity.ok(response)

        } catch (e: Exception) {
            ResponseEntity.badRequest().body(
                ComplaintResponse(
                    success = false,
                    message = e.message ?: "Complaint registration failed"
                )
            )
        }
    }

    @GetMapping("/usn/{uniqueServiceNumber}")
    fun getComplaintsByUSN(
        @PathVariable uniqueServiceNumber: String
    ): ResponseEntity<ComplaintListResponse> {

        return try {
            val response = complaintService.getComplaintsByUSN(uniqueServiceNumber)
            ResponseEntity.ok(response)

        } catch (e: Exception) {
            ResponseEntity.badRequest().body(
                ComplaintListResponse(
                    success = false,
                    message = e.message ?: "Failed to retrieve complaints"
                )
            )
        }
    }

}