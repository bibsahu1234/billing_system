package com.electricity.bill_system.billing.service

import jakarta.annotation.PostConstruct
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption

@Service
class FileStorageService {

    @Value("\${file.upload.dir}")
    private lateinit var uploadDir: String

    @PostConstruct
    fun init() {
        try {
            Files.createDirectories(Paths.get(uploadDir))
        } catch (e: Exception) {
            throw RuntimeException("Could not create upload directory!", e)
        }
    }

    fun storeFile(file: MultipartFile): String {

        if (file.isEmpty) {
            throw RuntimeException("Failed to store empty file")
        }

        val originalFilename = file.originalFilename
            ?: throw RuntimeException("File name is null")

        val allowedExtensions = listOf("pdf", "jpg", "jpeg", "png", "doc", "txt", "docx")
        val fileExtension = originalFilename.substringAfterLast(".", "")

        if (!allowedExtensions.contains(fileExtension.lowercase())) {
            throw RuntimeException(
                "File type not allowed. Allowed types: pdf, jpg, jpeg, png, doc, txt, docx"
            )
        }

        val timestamp = System.currentTimeMillis()
        val uniqueFilename = "${timestamp}_${originalFilename}"

        try {
            val targetLocation = Paths.get(uploadDir).resolve(uniqueFilename)
            Files.copy(file.inputStream, targetLocation)

            return uniqueFilename

        } catch (e: Exception) {
            throw RuntimeException("Failed to store file: ${e.message}", e)
        }
    }

}