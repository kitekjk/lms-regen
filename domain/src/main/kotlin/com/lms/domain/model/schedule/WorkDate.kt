package com.lms.domain.model.schedule

import java.time.DayOfWeek
import java.time.LocalDate

data class WorkDate(val value: LocalDate) {
    fun isWeekend(): Boolean = value.dayOfWeek == DayOfWeek.SATURDAY || value.dayOfWeek == DayOfWeek.SUNDAY
}
