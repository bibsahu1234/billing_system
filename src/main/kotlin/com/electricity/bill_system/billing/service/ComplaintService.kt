package com.electricity.bill_system.billing.service

import com.electricity.bill_system.billing.dto.ComplaintDetailsResponse
import com.electricity.bill_system.billing.dto.ComplaintListResponse
import com.electricity.bill_system.billing.dto.ComplaintRequest
import com.electricity.bill_system.billing.dto.ComplaintResponse
import com.electricity.bill_system.billing.entity.Complaint
import com.electricity.bill_system.billing.repository.BillRepository
import com.electricity.bill_system.billing.repository.ComplaintRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime
import java.util.UUID

@Service
class ComplaintService(
    private val complaintRepository: ComplaintRepository,
    private val billRepository: BillRepository,
    private val fileStorageService: FileStorageService
) {

    @Transactional
    fun registerComplaint(
        request: ComplaintRequest,
        document: MultipartFile?
    ): ComplaintResponse {

        // Step 1: Validate USN exists
        if (!billRepository.existsByUniqueServiceNumber(request.uniqueServiceNumber)) {
            throw RuntimeException("Bill not found with USN: ${request.uniqueServiceNumber}")
        }

        // Step 2: Get the bill
        val bill = billRepository.findByUniqueServiceNumber(request.uniqueServiceNumber)

        // Step 3: Check if this bill already has a complaint (One-to-One enforcement)
        if (complaintRepository.existsByBillId(bill.id!!)) {
            throw RuntimeException(
                "Complaint already exists for this bill. Each bill can have only one complaint."
            )
        }

        // Step 4: Handle file upload (if provided)
        var documentPath: String? = null
        if (document != null && !document.isEmpty) {
            try {
                documentPath = fileStorageService.storeFile(document)
            } catch (e: Exception) {
                throw RuntimeException("File upload failed: ${e.message}")
            }
        }

        // Step 5: Generate unique complaint number
        val complaintNumber = "CMP-${UUID.randomUUID().toString().take(10).uppercase()}"

        // Step 6: Create complaint entity
        val complaint = Complaint(
            complaintNumber = complaintNumber,
            category = request.category,
            subCategory = request.subCategory,
            email = request.email,
            mobileNumber = request.mobileNumber,
            documentPath = documentPath,
            status = "OPEN",
            createdAt = LocalDateTime.now(),
            bill = bill
        )

        // Step 7: Save complaint
        val savedComplaint = complaintRepository.save(complaint)

        // Step 8: Update bill's complaint reference (bidirectional relationship)
        bill.complaint = savedComplaint
        billRepository.save(bill)

        // Step 9: Return success response
        return ComplaintResponse(
            success = true,
            message = "Complaint registered successfully",
            complaintNumber = savedComplaint.complaintNumber,
            complaintId = savedComplaint.id!!
        )
    }

    @Transactional
    fun getComplaintsByUSN(uniqueServiceNumber: String): ComplaintListResponse {

        // Step 1: Validate USN exists
        if (!billRepository.existsByUniqueServiceNumber(uniqueServiceNumber)) {
            throw RuntimeException("No bills found for USN: $uniqueServiceNumber")
        }

        // Step 2: Get all complaints for this USN
        val complaints = complaintRepository.findComplaintsByUniqueServiceNumber(uniqueServiceNumber)

        // Step 3: Check if complaints exist
        if (complaints.isEmpty()) {
            return ComplaintListResponse(
                success = true,
                message = "No complaints found for this USN",
                uniqueServiceNumber = uniqueServiceNumber,
                totalComplaints = 0,
                complaints = emptyList()
            )
        }

        // Step 4: Map to DTOs
        val complaintDetailsList = complaints.map { complaint ->
            ComplaintDetailsResponse(
                complaintId = complaint.id!!,
                complaintNumber = complaint.complaintNumber,
                category = complaint.category,
                subCategory = complaint.subCategory,
                email = complaint.email,
                mobileNumber = complaint.mobileNumber,
                documentPath = complaint.documentPath,
                status = complaint.status,
                createdAt = complaint.createdAt
            )
        }

        // Step 5: Return response
        return ComplaintListResponse(
            success = true,
            message = "Complaints retrieved successfully",
            uniqueServiceNumber = uniqueServiceNumber,
            totalComplaints = complaints.size,
            complaints = complaintDetailsList
        )
    }


}