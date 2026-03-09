package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.payroll.PayrollDetail
import com.lms.domain.model.payroll.PayrollDetailId
import com.lms.domain.model.payroll.PayrollId
import com.lms.domain.model.payroll.WorkType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "payroll_details")
class JpaPayrollDetail(
    @Id
    @Column(name = "payroll_detail_id")
    val payrollDetailId: String = "",

    @Column(name = "payroll_id", nullable = false)
    val payrollId: String = "",

    @Column(name = "work_date", nullable = false)
    val workDate: LocalDate = LocalDate.now(),

    @Enumerated(EnumType.STRING)
    @Column(name = "work_type", nullable = false)
    val workType: WorkType = WorkType.WEEKDAY,

    @Column(name = "hours", nullable = false, precision = 5, scale = 2)
    val hours: BigDecimal = BigDecimal.ZERO,

    @Column(name = "hourly_rate", nullable = false, precision = 10, scale = 2)
    val hourlyRate: BigDecimal = BigDecimal.ZERO,

    @Column(name = "multiplier", nullable = false, precision = 4, scale = 2)
    val multiplier: BigDecimal = BigDecimal.ONE,

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    val amount: BigDecimal = BigDecimal.ZERO,
) {
    fun toDomain(): PayrollDetail = PayrollDetail(
        id = PayrollDetailId(payrollDetailId),
        payrollId = PayrollId(payrollId),
        workDate = workDate,
        workType = workType,
        hours = hours,
        hourlyRate = hourlyRate,
        multiplier = multiplier,
        amount = amount,
    )

    companion object {
        fun fromDomain(detail: PayrollDetail): JpaPayrollDetail = JpaPayrollDetail(
            payrollDetailId = detail.id.value,
            payrollId = detail.payrollId.value,
            workDate = detail.workDate,
            workType = detail.workType,
            hours = detail.hours,
            hourlyRate = detail.hourlyRate,
            multiplier = detail.multiplier,
            amount = detail.amount,
        )
    }
}
