package com.lms.infrastructure.persistence.repository

import com.lms.infrastructure.persistence.entity.JpaEmployee
import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataEmployeeRepository : JpaRepository<JpaEmployee, String> {
    fun findByUserId(userId: String): JpaEmployee?
    fun existsByUserId(userId: String): Boolean
    fun findByStoreId(storeId: String): List<JpaEmployee>
}
