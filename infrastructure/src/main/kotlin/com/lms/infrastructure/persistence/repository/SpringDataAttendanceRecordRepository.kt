package com.lms.infrastructure.persistence.repository

import com.lms.infrastructure.persistence.entity.JpaAttendanceRecord
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate

interface SpringDataAttendanceRecordRepository : JpaRepository<JpaAttendanceRecord, String> {
    fun findByEmployeeIdAndAttendanceDate(employeeId: String, attendanceDate: LocalDate): JpaAttendanceRecord?

    fun findByEmployeeIdAndAttendanceDateBetween(
        employeeId: String,
        startDate: LocalDate,
        endDate: LocalDate,
    ): List<JpaAttendanceRecord>

    @Query(
        """
        SELECT ar FROM JpaAttendanceRecord ar
        JOIN JpaEmployee e ON ar.employeeId = e.employeeId
        WHERE e.storeId = :storeId
        AND ar.attendanceDate BETWEEN :startDate AND :endDate
        """,
    )
    fun findByStoreIdAndDateRange(
        @Param("storeId") storeId: String,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate,
    ): List<JpaAttendanceRecord>
}
