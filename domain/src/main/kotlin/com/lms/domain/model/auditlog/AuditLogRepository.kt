package com.lms.domain.model.auditlog

interface AuditLogRepository {
    fun save(auditLog: AuditLog): AuditLog
    fun findByEntityTypeAndEntityId(entityType: EntityType, entityId: String): List<AuditLog>
}
