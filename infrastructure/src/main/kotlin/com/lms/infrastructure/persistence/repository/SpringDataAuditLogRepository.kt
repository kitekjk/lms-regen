package com.lms.infrastructure.persistence.repository

import com.lms.domain.model.auditlog.EntityType
import com.lms.infrastructure.persistence.entity.JpaAuditLog
import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataAuditLogRepository : JpaRepository<JpaAuditLog, String> {
    fun findByEntityTypeAndEntityId(entityType: EntityType, entityId: String): List<JpaAuditLog>
}
