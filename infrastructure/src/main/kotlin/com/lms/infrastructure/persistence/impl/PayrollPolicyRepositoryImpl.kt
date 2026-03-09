package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.payroll.PayrollPolicy
import com.lms.domain.model.payroll.PayrollPolicyId
import com.lms.domain.model.payroll.PayrollPolicyRepository
import com.lms.domain.model.payroll.PolicyType
import com.lms.infrastructure.persistence.entity.JpaPayrollPolicy
import com.lms.infrastructure.persistence.repository.SpringDataPayrollPolicyRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class PayrollPolicyRepositoryImpl(private val springDataPayrollPolicyRepository: SpringDataPayrollPolicyRepository,) :
    PayrollPolicyRepository {

    override fun findById(id: PayrollPolicyId): PayrollPolicy? =
        springDataPayrollPolicyRepository.findByIdOrNull(id.value)?.toDomain()

    override fun findByPolicyType(policyType: PolicyType): List<PayrollPolicy> =
        springDataPayrollPolicyRepository.findByPolicyType(policyType).map { it.toDomain() }

    override fun findEffectiveOn(date: LocalDate): List<PayrollPolicy> =
        springDataPayrollPolicyRepository.findEffectiveOn(date).map { it.toDomain() }

    override fun findAll(): List<PayrollPolicy> = springDataPayrollPolicyRepository.findAll().map { it.toDomain() }

    override fun save(payrollPolicy: PayrollPolicy): PayrollPolicy = springDataPayrollPolicyRepository
        .save(JpaPayrollPolicy.fromDomain(payrollPolicy))
        .toDomain()

    override fun delete(payrollPolicy: PayrollPolicy) {
        springDataPayrollPolicyRepository.deleteById(payrollPolicy.id.value)
    }
}
