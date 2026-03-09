package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.payroll.PayrollPolicy
import com.lms.domain.model.payroll.PayrollPolicyId
import com.lms.domain.model.payroll.PolicyEffectivePeriod
import com.lms.domain.model.payroll.PolicyMultiplier
import com.lms.domain.model.payroll.PolicyType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(name = "payroll_policies")
class JpaPayrollPolicy(
    @Id
    @Column(name = "payroll_policy_id")
    val payrollPolicyId: String = "",

    @Enumerated(EnumType.STRING)
    @Column(name = "policy_type", nullable = false)
    val policyType: PolicyType = PolicyType.OVERTIME_WEEKDAY,

    @Column(name = "multiplier", nullable = false, precision = 4, scale = 2)
    val multiplier: BigDecimal = BigDecimal.ONE,

    @Column(name = "effective_from", nullable = false)
    val effectiveFrom: LocalDate = LocalDate.now(),

    @Column(name = "effective_to")
    val effectiveTo: LocalDate? = null,

    @Column(name = "description")
    val description: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
) {
    @PrePersist
    fun onPrePersist() {
        updatedAt = Instant.now()
    }

    @PreUpdate
    fun onPreUpdate() {
        updatedAt = Instant.now()
    }

    fun toDomain(): PayrollPolicy = PayrollPolicy.reconstruct(
        id = PayrollPolicyId(payrollPolicyId),
        policyType = policyType,
        multiplier = PolicyMultiplier(multiplier),
        effectivePeriod = PolicyEffectivePeriod(
            effectiveFrom = effectiveFrom,
            effectiveTo = effectiveTo,
        ),
        description = description,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(policy: PayrollPolicy): JpaPayrollPolicy = JpaPayrollPolicy(
            payrollPolicyId = policy.id.value,
            policyType = policy.policyType,
            multiplier = policy.multiplier.value,
            effectiveFrom = policy.effectivePeriod.effectiveFrom,
            effectiveTo = policy.effectivePeriod.effectiveTo,
            description = policy.description,
            createdAt = policy.createdAt,
        )
    }
}
