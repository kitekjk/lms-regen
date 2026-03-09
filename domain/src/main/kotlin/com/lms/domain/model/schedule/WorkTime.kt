package com.lms.domain.model.schedule

import java.time.Duration
import java.time.LocalTime

data class WorkTime(val startTime: LocalTime, val endTime: LocalTime) {
    init {
        require(endTime.isAfter(startTime)) {
            "종료 시간은 시작 시간보다 이후여야 합니다"
        }
    }

    fun workHours(): Double {
        val duration = Duration.between(startTime, endTime)
        return duration.toMinutes().toDouble() / 60.0
    }
}
