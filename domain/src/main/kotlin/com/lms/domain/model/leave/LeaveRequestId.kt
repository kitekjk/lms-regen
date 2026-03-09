package com.lms.domain.model.leave

import java.util.UUID

@JvmInline
value class LeaveRequestId(val value: String) {
    companion object {
        fun generate(): LeaveRequestId = LeaveRequestId(UUID.randomUUID().toString())
    }
}
