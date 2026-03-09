package com.lms.application.payroll

import com.lms.domain.model.payroll.PayrollBatchHistory
import com.lms.domain.model.payroll.PayrollBatchHistoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate

data class GetPayrollBatchHistoryCommand(val startDate: LocalDate, val endDate: LocalDate)

data class PayrollBatchHistoryResult(
    val id: String,
    val period: String,
    val storeId: String?,
    val status: String,
    val totalCount: Int,
    val successCount: Int,
    val failureCount: Int,
    val startedAt: Instant,
    val completedAt: Instant?,
    val errorMessage: String?
) {
    companion object {
        fun from(history: PayrollBatchHistory): PayrollBatchHistoryResult = PayrollBatchHistoryResult(
            id = history.id.value,
            period = history.period.value,
            storeId = history.storeId?.value,
            status = history.status.name,
            totalCount = history.totalCount,
            successCount = history.successCount,
            failureCount = history.failureCount,
            startedAt = history.startedAt,
            completedAt = history.completedAt,
            errorMessage = history.errorMessage
        )
    }
}

@Service
@Transactional(readOnly = true)
class GetPayrollBatchHistoryAppService(private val payrollBatchHistoryRepository: PayrollBatchHistoryRepository) {
    fun execute(command: GetPayrollBatchHistoryCommand): List<PayrollBatchHistoryResult> =
        payrollBatchHistoryRepository.findByDateRange(command.startDate, command.endDate)
            .map { PayrollBatchHistoryResult.from(it) }
}
