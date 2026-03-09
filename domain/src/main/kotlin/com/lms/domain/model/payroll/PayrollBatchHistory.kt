package com.lms.domain.model.payroll

import com.lms.domain.model.store.StoreId
import java.time.Instant

data class PayrollBatchHistory private constructor(
    val id: PayrollBatchHistoryId,
    val period: PayrollPeriod,
    val storeId: StoreId?,
    val status: BatchStatus,
    val totalCount: Int,
    val successCount: Int,
    val failureCount: Int,
    val startedAt: Instant,
    val completedAt: Instant?,
    val errorMessage: String?,
    val createdAt: Instant
) {
    companion object {
        fun create(
            period: PayrollPeriod,
            storeId: StoreId?,
            totalCount: Int,
            startedAt: Instant,
            createdAt: Instant
        ): PayrollBatchHistory = PayrollBatchHistory(
            id = PayrollBatchHistoryId.generate(),
            period = period,
            storeId = storeId,
            status = BatchStatus.RUNNING,
            totalCount = totalCount,
            successCount = 0,
            failureCount = 0,
            startedAt = startedAt,
            completedAt = null,
            errorMessage = null,
            createdAt = createdAt
        )

        fun reconstruct(
            id: PayrollBatchHistoryId,
            period: PayrollPeriod,
            storeId: StoreId?,
            status: BatchStatus,
            totalCount: Int,
            successCount: Int,
            failureCount: Int,
            startedAt: Instant,
            completedAt: Instant?,
            errorMessage: String?,
            createdAt: Instant
        ): PayrollBatchHistory = PayrollBatchHistory(
            id = id,
            period = period,
            storeId = storeId,
            status = status,
            totalCount = totalCount,
            successCount = successCount,
            failureCount = failureCount,
            startedAt = startedAt,
            completedAt = completedAt,
            errorMessage = errorMessage,
            createdAt = createdAt
        )
    }
}
