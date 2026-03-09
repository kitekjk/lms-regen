package com.lms.domain.model.auditlog

import java.util.UUID

@JvmInline
value class AuditLogId(val value: String) {
    companion object {
        fun generate(): AuditLogId = AuditLogId(UUID.randomUUID().toString())
    }
}
