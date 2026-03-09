package com.lms.domain.model.attendance

import java.time.Duration
import java.time.Instant
import kotlin.math.round

data class AttendanceTime(val checkInTime: Instant, val checkOutTime: Instant?) {
    fun calculateWorkHours(): Double? {
        if (checkOutTime == null) return null
        val duration = Duration.between(checkInTime, checkOutTime)
        val hours = duration.toMinutes().toDouble() / 60.0
        return round(hours * 100) / 100
    }
}
