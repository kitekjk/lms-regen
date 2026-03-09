package com.lms.infrastructure.persistence.repository

import com.lms.infrastructure.persistence.entity.JpaUser
import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataUserRepository : JpaRepository<JpaUser, String> {
    fun findByEmail(email: String): JpaUser?
    fun existsByEmail(email: String): Boolean
}
