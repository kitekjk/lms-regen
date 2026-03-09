package com.lms.domain.model.payroll

import java.time.LocalDate

interface PayrollPolicyRepository {
    fun findById(id: PayrollPolicyId): PayrollPolicy?
    fun findByPolicyType(policyType: PolicyType): List<PayrollPolicy>
    fun findEffectiveOn(date: LocalDate): List<PayrollPolicy>
    fun findAll(): List<PayrollPolicy>
    fun save(payrollPolicy: PayrollPolicy): PayrollPolicy
    fun delete(payrollPolicy: PayrollPolicy)
}
