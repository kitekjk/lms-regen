package com.lms.domain.model.payroll

import java.util.UUID

@JvmInline
value class PayrollId(val value: String) {
    companion object {
        fun generate(): PayrollId = PayrollId(UUID.randomUUID().toString())
    }
}
