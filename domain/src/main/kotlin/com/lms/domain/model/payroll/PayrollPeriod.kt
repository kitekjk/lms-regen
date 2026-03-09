package com.lms.domain.model.payroll

data class PayrollPeriod(val value: String) {
    init {
        require(PERIOD_PATTERN.matches(value)) {
            "급여 기간은 YYYY-MM 형식이어야 합니다: $value"
        }
    }

    companion object {
        private val PERIOD_PATTERN = Regex("^\\d{4}-(0[1-9]|1[0-2])$")
    }
}
