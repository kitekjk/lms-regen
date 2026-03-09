package com.lms.domain.model.employee

import java.math.BigDecimal

enum class EmployeeType(val description: String, val initialLeave: BigDecimal) {
    REGULAR("정규직", BigDecimal("15.0")),
    IRREGULAR("계약직", BigDecimal("11.0")),
    PART_TIME("아르바이트", BigDecimal("0.0"))
}
