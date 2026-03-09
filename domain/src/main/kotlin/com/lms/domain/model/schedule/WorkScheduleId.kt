package com.lms.domain.model.schedule

import java.util.UUID

@JvmInline
value class WorkScheduleId(val value: String) {
    companion object {
        fun generate(): WorkScheduleId = WorkScheduleId(UUID.randomUUID().toString())
    }
}
