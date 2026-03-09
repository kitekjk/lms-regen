package com.lms.domain.model.payroll

import java.time.LocalDate

interface PayrollBatchHistoryRepository {
    fun findById(id: PayrollBatchHistoryId): PayrollBatchHistory?
    fun findByDateRange(startDate: LocalDate, endDate: LocalDate): List<PayrollBatchHistory>
    fun save(history: PayrollBatchHistory): PayrollBatchHistory
}
