package com.lms.domain.model.payroll

import java.math.BigDecimal
import java.math.RoundingMode

data class PayrollAmount(val baseAmount: BigDecimal, val overtimeAmount: BigDecimal) {
    init {
        require(baseAmount >= BigDecimal.ZERO) { "기본급은 0 이상이어야 합니다" }
        require(overtimeAmount >= BigDecimal.ZERO) { "초과근무수당은 0 이상이어야 합니다" }
    }

    val totalAmount: BigDecimal
        get() = baseAmount.add(overtimeAmount).setScale(2, RoundingMode.HALF_UP)
}
