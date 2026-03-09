package com.lms.infrastructure.persistence.repository

import com.lms.infrastructure.persistence.entity.JpaPayrollDetail
import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataPayrollDetailRepository : JpaRepository<JpaPayrollDetail, String> {
    fun findByPayrollId(payrollId: String): List<JpaPayrollDetail>
}
