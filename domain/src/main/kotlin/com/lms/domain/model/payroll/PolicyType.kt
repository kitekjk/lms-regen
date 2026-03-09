package com.lms.domain.model.payroll

enum class PolicyType(val description: String) {
    OVERTIME_WEEKDAY("평일 초과근무"),
    OVERTIME_WEEKEND("주말 초과근무"),
    OVERTIME_HOLIDAY("공휴일 초과근무"),
    NIGHT_SHIFT("야간 근무"),
    HOLIDAY_WORK("공휴일 근무"),
    BONUS("상여금"),
    ALLOWANCE("수당")
}
