package com.lms.domain.model.payroll

import com.lms.domain.model.employee.EmployeeId

interface PayrollRepository {
    fun findById(id: PayrollId): Payroll?
    fun findByEmployeeIdAndPeriod(employeeId: EmployeeId, period: PayrollPeriod): Payroll?
    fun findByEmployeeId(employeeId: EmployeeId): List<Payroll>
    fun findByPeriod(period: PayrollPeriod): List<Payroll>
    fun save(payroll: Payroll): Payroll
}
