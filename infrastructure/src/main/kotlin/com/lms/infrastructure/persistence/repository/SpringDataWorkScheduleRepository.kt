package com.lms.infrastructure.persistence.repository

import com.lms.infrastructure.persistence.entity.JpaWorkSchedule
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate

interface SpringDataWorkScheduleRepository : JpaRepository<JpaWorkSchedule, String> {
    fun findByEmployeeIdAndWorkDate(employeeId: String, workDate: LocalDate): JpaWorkSchedule?
    fun findByEmployeeId(employeeId: String): List<JpaWorkSchedule>
    fun findByStoreIdAndWorkDateBetween(
        storeId: String,
        startDate: LocalDate,
        endDate: LocalDate,
    ): List<JpaWorkSchedule>
}
