package com.lms.domain.model.payroll

import java.math.BigDecimal
import java.time.LocalDate

data class PayrollDetail(
    val id: PayrollDetailId,
    val payrollId: PayrollId,
    val workDate: LocalDate,
    val workType: WorkType,
    val hours: BigDecimal,
    val hourlyRate: BigDecimal,
    val multiplier: BigDecimal,
    val amount: BigDecimal
)
