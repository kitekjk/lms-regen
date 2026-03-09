package com.lms.domain.model.leave

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class LeavePeriod(val startDate: LocalDate, val endDate: LocalDate) {
    init {
        require(!endDate.isBefore(startDate)) {
            "종료일은 시작일 이후여야 합니다"
        }
    }

    fun dayCount(): Long = ChronoUnit.DAYS.between(startDate, endDate) + 1

    fun overlapsWith(other: LeavePeriod): Boolean =
        !startDate.isAfter(other.endDate) && !endDate.isBefore(other.startDate)
}
