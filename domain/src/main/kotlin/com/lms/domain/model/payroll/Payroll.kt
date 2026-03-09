package com.lms.domain.model.payroll

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.PayrollException
import com.lms.domain.model.employee.EmployeeId
import java.time.Instant

data class Payroll private constructor(
    val id: PayrollId,
    val employeeId: EmployeeId,
    val period: PayrollPeriod,
    val amount: PayrollAmount,
    val calculatedAt: Instant,
    val isPaid: Boolean,
    val paidAt: Instant?,
    val createdAt: Instant
) {
    companion object {
        fun create(
            employeeId: EmployeeId,
            period: PayrollPeriod,
            amount: PayrollAmount,
            calculatedAt: Instant,
            createdAt: Instant
        ): Payroll = Payroll(
            id = PayrollId.generate(),
            employeeId = employeeId,
            period = period,
            amount = amount,
            calculatedAt = calculatedAt,
            isPaid = false,
            paidAt = null,
            createdAt = createdAt
        )

        fun reconstruct(
            id: PayrollId,
            employeeId: EmployeeId,
            period: PayrollPeriod,
            amount: PayrollAmount,
            calculatedAt: Instant,
            isPaid: Boolean,
            paidAt: Instant?,
            createdAt: Instant
        ): Payroll = Payroll(
            id = id,
            employeeId = employeeId,
            period = period,
            amount = amount,
            calculatedAt = calculatedAt,
            isPaid = isPaid,
            paidAt = paidAt,
            createdAt = createdAt
        )
    }

    fun markAsPaid(context: DomainContext): Payroll {
        if (isPaid) {
            throw PayrollException(ErrorCode.PAYROLL002)
        }
        return copy(isPaid = true, paidAt = context.requestedAt)
    }
}
