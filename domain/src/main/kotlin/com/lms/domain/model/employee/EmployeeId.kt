package com.lms.domain.model.employee

import java.util.UUID

@JvmInline
value class EmployeeId(val value: String) {
    companion object {
        fun generate(): EmployeeId = EmployeeId(UUID.randomUUID().toString())
    }
}
