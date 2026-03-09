package com.lms.domain.model.payroll

import java.util.UUID

@JvmInline
value class PayrollDetailId(val value: String) {
    companion object {
        fun generate(): PayrollDetailId = PayrollDetailId(UUID.randomUUID().toString())
    }
}
