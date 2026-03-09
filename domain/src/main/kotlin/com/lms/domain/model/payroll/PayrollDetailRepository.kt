package com.lms.domain.model.payroll

interface PayrollDetailRepository {
    fun findByPayrollId(payrollId: PayrollId): List<PayrollDetail>
    fun saveAll(details: List<PayrollDetail>): List<PayrollDetail>
}
