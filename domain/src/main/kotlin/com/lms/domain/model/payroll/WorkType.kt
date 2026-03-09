package com.lms.domain.model.payroll

enum class WorkType(val description: String) {
    WEEKDAY("평일"),
    NIGHT("야간"),
    WEEKEND("주말"),
    HOLIDAY("공휴일")
}
