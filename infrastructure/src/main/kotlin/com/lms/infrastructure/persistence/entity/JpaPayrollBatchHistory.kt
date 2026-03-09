package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.payroll.BatchStatus
import com.lms.domain.model.payroll.PayrollBatchHistory
import com.lms.domain.model.payroll.PayrollBatchHistoryId
import com.lms.domain.model.payroll.PayrollPeriod
import com.lms.domain.model.store.StoreId
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "payroll_batch_histories")
class JpaPayrollBatchHistory(
    @Id
    @Column(name = "payroll_batch_history_id")
    val payrollBatchHistoryId: String = "",

    @Column(name = "period", nullable = false)
    val period: String = "",

    @Column(name = "store_id")
    val storeId: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    val status: BatchStatus = BatchStatus.RUNNING,

    @Column(name = "total_count", nullable = false)
    val totalCount: Int = 0,

    @Column(name = "success_count", nullable = false)
    val successCount: Int = 0,

    @Column(name = "failure_count", nullable = false)
    val failureCount: Int = 0,

    @Column(name = "started_at", nullable = false)
    val startedAt: Instant = Instant.now(),

    @Column(name = "completed_at")
    val completedAt: Instant? = null,

    @Column(name = "error_message")
    val errorMessage: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
) {
    @PrePersist
    fun onPrePersist() {
        updatedAt = Instant.now()
    }

    @PreUpdate
    fun onPreUpdate() {
        updatedAt = Instant.now()
    }

    fun toDomain(): PayrollBatchHistory = PayrollBatchHistory.reconstruct(
        id = PayrollBatchHistoryId(payrollBatchHistoryId),
        period = PayrollPeriod(period),
        storeId = storeId?.let { StoreId(it) },
        status = status,
        totalCount = totalCount,
        successCount = successCount,
        failureCount = failureCount,
        startedAt = startedAt,
        completedAt = completedAt,
        errorMessage = errorMessage,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(history: PayrollBatchHistory): JpaPayrollBatchHistory = JpaPayrollBatchHistory(
            payrollBatchHistoryId = history.id.value,
            period = history.period.value,
            storeId = history.storeId?.value,
            status = history.status,
            totalCount = history.totalCount,
            successCount = history.successCount,
            failureCount = history.failureCount,
            startedAt = history.startedAt,
            completedAt = history.completedAt,
            errorMessage = history.errorMessage,
            createdAt = history.createdAt,
        )
    }
}
