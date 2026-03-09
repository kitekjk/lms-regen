package com.lms.domain.model.payroll

import java.math.BigDecimal

data class PolicyMultiplier(val value: BigDecimal) {
    init {
        require(value >= BigDecimal.ZERO && value <= BigDecimal.TEN) {
            "배율은 0 이상 10 이하여야 합니다: $value"
        }
    }
}
