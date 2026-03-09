package com.lms.domain.model.payroll

import java.util.UUID

@JvmInline
value class PayrollBatchHistoryId(val value: String) {
    companion object {
        fun generate(): PayrollBatchHistoryId = PayrollBatchHistoryId(UUID.randomUUID().toString())
    }
}
