package com.lms.domain.model.auditlog

import java.time.Instant

data class AuditLog private constructor(
    val id: AuditLogId,
    val entityType: EntityType,
    val entityId: String,
    val actionType: ActionType,
    val performedBy: String,
    val performedByName: String,
    val performedAt: Instant,
    val oldValue: String?,
    val newValue: String?,
    val reason: String?,
    val clientIp: String?
) {
    companion object {
        fun create(
            entityType: EntityType,
            entityId: String,
            actionType: ActionType,
            performedBy: String,
            performedByName: String,
            performedAt: Instant,
            oldValue: String? = null,
            newValue: String? = null,
            reason: String? = null,
            clientIp: String? = null
        ): AuditLog = AuditLog(
            id = AuditLogId.generate(),
            entityType = entityType,
            entityId = entityId,
            actionType = actionType,
            performedBy = performedBy,
            performedByName = performedByName,
            performedAt = performedAt,
            oldValue = oldValue,
            newValue = newValue,
            reason = reason,
            clientIp = clientIp
        )
    }
}
