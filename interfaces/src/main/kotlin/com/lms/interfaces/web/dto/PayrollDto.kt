package com.lms.interfaces.web.dto

import com.lms.application.payroll.*
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

data class CalculatePayrollRequest(
    @field:NotBlank(message = "근로자 ID는 필수입니다")
    val employeeId: String,
    @field:NotBlank(message = "급여 기간은 필수입니다")
    val period: String,
    @field:NotNull(message = "시급은 필수입니다")
    val hourlyRate: BigDecimal
)

data class ExecutePayrollBatchRequest(
    @field:NotBlank(message = "급여 기간은 필수입니다")
    val period: String,
    val storeId: String?,
    @field:NotNull(message = "시급은 필수입니다")
    val hourlyRate: BigDecimal
)

data class CreatePayrollPolicyRequest(
    @field:NotBlank(message = "정책 유형은 필수입니다")
    val policyType: String,
    @field:NotNull(message = "배율은 필수입니다")
    val multiplier: BigDecimal,
    @field:NotNull(message = "유효 시작일은 필수입니다")
    val effectiveFrom: LocalDate,
    val effectiveTo: LocalDate?,
    val description: String?
)

data class UpdatePayrollPolicyRequest(val multiplier: BigDecimal?, val effectiveTo: LocalDate?)

data class PayrollResponse(
    val id: String,
    val employeeId: String,
    val period: String,
    val baseAmount: BigDecimal,
    val overtimeAmount: BigDecimal,
    val totalAmount: BigDecimal,
    val isPaid: Boolean,
    val calculatedAt: Instant
) {
    companion object {
        fun from(result: PayrollResult) = PayrollResponse(
            id = result.id,
            employeeId = result.employeeId,
            period = result.period,
            baseAmount = result.baseAmount,
            overtimeAmount = result.overtimeAmount,
            totalAmount = result.totalAmount,
            isPaid = result.isPaid,
            calculatedAt = result.calculatedAt
        )
    }
}

data class PayrollBatchResponse(
    val batchId: String,
    val period: String,
    val totalCount: Int,
    val successCount: Int,
    val failureCount: Int,
    val status: String
) {
    companion object {
        fun from(result: PayrollBatchResult) = PayrollBatchResponse(
            batchId = result.batchId,
            period = result.period,
            totalCount = result.totalCount,
            successCount = result.successCount,
            failureCount = result.failureCount,
            status = result.status
        )
    }
}

data class PayrollPolicyResponse(
    val id: String,
    val policyType: String,
    val multiplier: BigDecimal,
    val effectiveFrom: LocalDate,
    val effectiveTo: LocalDate?,
    val description: String?,
    val createdAt: Instant
) {
    companion object {
        fun from(result: PayrollPolicyResult) = PayrollPolicyResponse(
            id = result.id,
            policyType = result.policyType,
            multiplier = result.multiplier,
            effectiveFrom = result.effectiveFrom,
            effectiveTo = result.effectiveTo,
            description = result.description,
            createdAt = result.createdAt
        )
    }
}

data class PayrollBatchHistoryResponse(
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
        fun from(result: PayrollBatchHistoryResult) = PayrollBatchHistoryResponse(
            id = result.id,
            period = result.period,
            storeId = result.storeId,
            status = result.status,
            totalCount = result.totalCount,
            successCount = result.successCount,
            failureCount = result.failureCount,
            startedAt = result.startedAt,
            completedAt = result.completedAt,
            errorMessage = result.errorMessage
        )
    }
}
