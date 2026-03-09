package com.lms.infrastructure.persistence.repository

import com.lms.infrastructure.persistence.entity.JpaPayroll
import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataPayrollRepository : JpaRepository<JpaPayroll, String> {
    fun findByEmployeeIdAndPeriod(employeeId: String, period: String): JpaPayroll?
    fun findByEmployeeId(employeeId: String): List<JpaPayroll>
    fun findByPeriod(period: String): List<JpaPayroll>
}
