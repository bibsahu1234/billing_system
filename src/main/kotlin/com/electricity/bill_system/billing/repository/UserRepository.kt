package com.electricity.bill_system.billing.repository

import com.electricity.bill_system.billing.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, Long> {

    fun existsByEmail(email: String): Boolean

    fun existsByUsername(username: String): Boolean

}