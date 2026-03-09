package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.payroll.Payroll
import com.lms.domain.model.payroll.PayrollAmount
import com.lms.domain.model.payroll.PayrollId
import com.lms.domain.model.payroll.PayrollPeriod
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "payrolls")
class JpaPayroll(
    @Id
    @Column(name = "payroll_id")
    val payrollId: String = "",

    @Column(name = "employee_id", nullable = false)
    val employeeId: String = "",

    @Column(name = "period", nullable = false)
    val period: String = "",

    @Column(name = "base_amount", nullable = false, precision = 12, scale = 2)
    val baseAmount: BigDecimal = BigDecimal.ZERO,

    @Column(name = "overtime_amount", nullable = false, precision = 12, scale = 2)
    val overtimeAmount: BigDecimal = BigDecimal.ZERO,

    @Column(name = "calculated_at", nullable = false)
    val calculatedAt: Instant = Instant.now(),

    @Column(name = "is_paid", nullable = false)
    val isPaid: Boolean = false,

    @Column(name = "paid_at")
    val paidAt: Instant? = null,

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

    fun toDomain(): Payroll = Payroll.reconstruct(
        id = PayrollId(payrollId),
        employeeId = EmployeeId(employeeId),
        period = PayrollPeriod(period),
        amount = PayrollAmount(baseAmount = baseAmount, overtimeAmount = overtimeAmount),
        calculatedAt = calculatedAt,
        isPaid = isPaid,
        paidAt = paidAt,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(payroll: Payroll): JpaPayroll = JpaPayroll(
            payrollId = payroll.id.value,
            employeeId = payroll.employeeId.value,
            period = payroll.period.value,
            baseAmount = payroll.amount.baseAmount,
            overtimeAmount = payroll.amount.overtimeAmount,
            calculatedAt = payroll.calculatedAt,
            isPaid = payroll.isPaid,
            paidAt = payroll.paidAt,
            createdAt = payroll.createdAt,
        )
    }
}
