package com.lms.application.payroll

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.payroll.PayrollPeriod
import com.lms.domain.model.payroll.PayrollRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class GetPayrollCommand(val employeeId: String?, val period: String?)

@Service
@Transactional(readOnly = true)
class GetPayrollAppService(private val payrollRepository: PayrollRepository) {
    fun execute(command: GetPayrollCommand): List<PayrollResult> = when {
        command.employeeId != null && command.period != null -> {
            val payroll = payrollRepository.findByEmployeeIdAndPeriod(
                EmployeeId(command.employeeId),
                PayrollPeriod(command.period)
            )
            if (payroll != null) listOf(PayrollResult.from(payroll)) else emptyList()
        }
        command.employeeId != null -> {
            payrollRepository.findByEmployeeId(EmployeeId(command.employeeId))
                .map { PayrollResult.from(it) }
        }
        command.period != null -> {
            payrollRepository.findByPeriod(PayrollPeriod(command.period))
                .map { PayrollResult.from(it) }
        }
        else -> throw IllegalArgumentException("employeeId 또는 period가 필요합니다")
    }
}
