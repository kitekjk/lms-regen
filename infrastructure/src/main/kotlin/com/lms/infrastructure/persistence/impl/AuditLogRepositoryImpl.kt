package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.auditlog.AuditLog
import com.lms.domain.model.auditlog.AuditLogRepository
import com.lms.domain.model.auditlog.EntityType
import com.lms.infrastructure.persistence.entity.JpaAuditLog
import com.lms.infrastructure.persistence.repository.SpringDataAuditLogRepository
import org.springframework.stereotype.Repository

@Repository
class AuditLogRepositoryImpl(private val springDataAuditLogRepository: SpringDataAuditLogRepository,) :
    AuditLogRepository {

    override fun save(auditLog: AuditLog): AuditLog =
        springDataAuditLogRepository.save(JpaAuditLog.fromDomain(auditLog)).toDomain()

    override fun findByEntityTypeAndEntityId(entityType: EntityType, entityId: String): List<AuditLog> =
        springDataAuditLogRepository
            .findByEntityTypeAndEntityId(entityType, entityId)
            .map { it.toDomain() }
}
