package com.lms.domain.model.payroll

import java.util.UUID

@JvmInline
value class PayrollPolicyId(val value: String) {
    companion object {
        fun generate(): PayrollPolicyId = PayrollPolicyId(UUID.randomUUID().toString())
    }
}
