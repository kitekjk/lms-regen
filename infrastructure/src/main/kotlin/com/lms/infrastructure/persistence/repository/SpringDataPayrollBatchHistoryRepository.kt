package com.lms.infrastructure.persistence.repository

import com.lms.infrastructure.persistence.entity.JpaPayrollBatchHistory
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate

interface SpringDataPayrollBatchHistoryRepository : JpaRepository<JpaPayrollBatchHistory, String> {

    @Query(
        """
        SELECT h FROM JpaPayrollBatchHistory h
        WHERE CAST(h.startedAt AS localdate) BETWEEN :startDate AND :endDate
        """,
    )
    fun findByDateRange(
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate,
    ): List<JpaPayrollBatchHistory>
}
