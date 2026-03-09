package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.payroll.PayrollBatchHistory
import com.lms.domain.model.payroll.PayrollBatchHistoryId
import com.lms.domain.model.payroll.PayrollBatchHistoryRepository
import com.lms.infrastructure.persistence.entity.JpaPayrollBatchHistory
import com.lms.infrastructure.persistence.repository.SpringDataPayrollBatchHistoryRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class PayrollBatchHistoryRepositoryImpl(
    private val springDataPayrollBatchHistoryRepository: SpringDataPayrollBatchHistoryRepository,
) : PayrollBatchHistoryRepository {

    override fun findById(id: PayrollBatchHistoryId): PayrollBatchHistory? =
        springDataPayrollBatchHistoryRepository.findByIdOrNull(id.value)?.toDomain()

    override fun findByDateRange(startDate: LocalDate, endDate: LocalDate): List<PayrollBatchHistory> =
        springDataPayrollBatchHistoryRepository.findByDateRange(startDate, endDate).map { it.toDomain() }

    override fun save(history: PayrollBatchHistory): PayrollBatchHistory = springDataPayrollBatchHistoryRepository
        .save(JpaPayrollBatchHistory.fromDomain(history))
        .toDomain()
}
