package com.lms.application.payroll

import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.payroll.*
import com.lms.domain.model.store.StoreId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant

data class ExecutePayrollBatchCommand(val period: String, val storeId: String?, val hourlyRate: BigDecimal)

data class PayrollBatchResult(
    val batchId: String,
    val period: String,
    val totalCount: Int,
    val successCount: Int,
    val failureCount: Int,
    val status: String
)

@Service
@Transactional
class ExecutePayrollBatchAppService(
    private val employeeRepository: EmployeeRepository,
    private val calculatePayrollAppService: CalculatePayrollAppService,
    private val payrollBatchHistoryRepository: PayrollBatchHistoryRepository
) {
    fun execute(command: ExecutePayrollBatchCommand): PayrollBatchResult {
        val employees = if (command.storeId != null) {
            employeeRepository.findByStoreId(StoreId(command.storeId))
        } else {
            // storeId가 없으면 빈 리스트 반환 (전체 조회 미지원)
            emptyList()
        }.filter { it.isActive }

        val now = Instant.now()
        val payrollPeriod = PayrollPeriod(command.period)
        var history = PayrollBatchHistory.create(
            period = payrollPeriod,
            storeId = command.storeId?.let { StoreId(it) },
            totalCount = employees.size,
            startedAt = now,
            createdAt = now
        )

        var successCount = 0
        var failureCount = 0
        val errors = mutableListOf<String>()

        for (employee in employees) {
            try {
                calculatePayrollAppService.execute(
                    CalculatePayrollCommand(
                        employeeId = employee.id.value,
                        period = command.period,
                        hourlyRate = command.hourlyRate
                    )
                )
                successCount++
            } catch (e: Exception) {
                failureCount++
                errors.add("${employee.id.value}: ${e.message}")
            }
        }

        history = PayrollBatchHistory.reconstruct(
            id = history.id,
            period = history.period,
            storeId = history.storeId,
            status = if (failureCount == 0) BatchStatus.COMPLETED else BatchStatus.FAILED,
            totalCount = employees.size,
            successCount = successCount,
            failureCount = failureCount,
            startedAt = history.startedAt,
            completedAt = Instant.now(),
            errorMessage = if (errors.isEmpty()) null else errors.joinToString("; "),
            createdAt = history.createdAt
        )

        payrollBatchHistoryRepository.save(history)

        return PayrollBatchResult(
            batchId = history.id.value,
            period = command.period,
            totalCount = employees.size,
            successCount = successCount,
            failureCount = failureCount,
            status = history.status.name
        )
    }
}
