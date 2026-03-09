package com.lms.domain.model.attendance

import java.util.UUID

@JvmInline
value class AttendanceRecordId(val value: String) {
    companion object {
        fun generate(): AttendanceRecordId = AttendanceRecordId(UUID.randomUUID().toString())
    }
}
