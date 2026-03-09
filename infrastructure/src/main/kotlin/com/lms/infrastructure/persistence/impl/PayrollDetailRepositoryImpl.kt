package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.payroll.PayrollDetail
import com.lms.domain.model.payroll.PayrollDetailRepository
import com.lms.domain.model.payroll.PayrollId
import com.lms.infrastructure.persistence.entity.JpaPayrollDetail
import com.lms.infrastructure.persistence.repository.SpringDataPayrollDetailRepository
import org.springframework.stereotype.Repository

@Repository
class PayrollDetailRepositoryImpl(private val springDataPayrollDetailRepository: SpringDataPayrollDetailRepository,) :
    PayrollDetailRepository {

    override fun findByPayrollId(payrollId: PayrollId): List<PayrollDetail> =
        springDataPayrollDetailRepository.findByPayrollId(payrollId.value).map { it.toDomain() }

    override fun saveAll(details: List<PayrollDetail>): List<PayrollDetail> = springDataPayrollDetailRepository
        .saveAll(details.map { JpaPayrollDetail.fromDomain(it) })
        .map { it.toDomain() }
}
