package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.auditlog.ActionType
import com.lms.domain.model.auditlog.AuditLog
import com.lms.domain.model.auditlog.EntityType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "audit_logs")
class JpaAuditLog(
    @Id
    @Column(name = "audit_log_id")
    val auditLogId: String = "",

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false)
    val entityType: EntityType = EntityType.USER,

    @Column(name = "entity_id", nullable = false)
    val entityId: String = "",

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    val actionType: ActionType = ActionType.CREATE,

    @Column(name = "performed_by", nullable = false)
    val performedBy: String = "",

    @Column(name = "performed_by_name", nullable = false)
    val performedByName: String = "",

    @Column(name = "performed_at", nullable = false)
    val performedAt: Instant = Instant.now(),

    @Column(name = "old_value", columnDefinition = "TEXT")
    val oldValue: String? = null,

    @Column(name = "new_value", columnDefinition = "TEXT")
    val newValue: String? = null,

    @Column(name = "reason")
    val reason: String? = null,

    @Column(name = "client_ip")
    val clientIp: String? = null,
) {
    fun toDomain(): AuditLog = AuditLog.create(
        entityType = entityType,
        entityId = entityId,
        actionType = actionType,
        performedBy = performedBy,
        performedByName = performedByName,
        performedAt = performedAt,
        oldValue = oldValue,
        newValue = newValue,
        reason = reason,
        clientIp = clientIp,
    )

    companion object {
        fun fromDomain(auditLog: AuditLog): JpaAuditLog = JpaAuditLog(
            auditLogId = auditLog.id.value,
            entityType = auditLog.entityType,
            entityId = auditLog.entityId,
            actionType = auditLog.actionType,
            performedBy = auditLog.performedBy,
            performedByName = auditLog.performedByName,
            performedAt = auditLog.performedAt,
            oldValue = auditLog.oldValue,
            newValue = auditLog.newValue,
            reason = auditLog.reason,
            clientIp = auditLog.clientIp,
        )
    }
}
