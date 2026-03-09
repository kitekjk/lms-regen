package com.lms.domain.model.payroll

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.PayrollPolicyException
import java.time.Instant
import java.time.LocalDate

data class PayrollPolicy private constructor(
    val id: PayrollPolicyId,
    val policyType: PolicyType,
    val multiplier: PolicyMultiplier,
    val effectivePeriod: PolicyEffectivePeriod,
    val description: String?,
    val createdAt: Instant
) {
    companion object {
        fun create(
            policyType: PolicyType,
            multiplier: PolicyMultiplier,
            effectivePeriod: PolicyEffectivePeriod,
            description: String?,
            createdAt: Instant
        ): PayrollPolicy = PayrollPolicy(
            id = PayrollPolicyId.generate(),
            policyType = policyType,
            multiplier = multiplier,
            effectivePeriod = effectivePeriod,
            description = description,
            createdAt = createdAt
        )

        fun reconstruct(
            id: PayrollPolicyId,
            policyType: PolicyType,
            multiplier: PolicyMultiplier,
            effectivePeriod: PolicyEffectivePeriod,
            description: String?,
            createdAt: Instant
        ): PayrollPolicy = PayrollPolicy(
            id = id,
            policyType = policyType,
            multiplier = multiplier,
            effectivePeriod = effectivePeriod,
            description = description,
            createdAt = createdAt
        )
    }

    fun updateMultiplier(context: DomainContext, multiplier: PolicyMultiplier): PayrollPolicy {
        if (!isEffectiveOn(LocalDate.ofInstant(context.requestedAt, java.time.ZoneOffset.UTC))) {
            throw PayrollPolicyException(ErrorCode.PAYROLL_POLICY002)
        }
        return copy(multiplier = multiplier)
    }

    fun updateEffectiveTo(context: DomainContext, effectiveTo: LocalDate): PayrollPolicy =
        copy(effectivePeriod = effectivePeriod.copy(effectiveTo = effectiveTo))

    fun isEffectiveOn(date: LocalDate): Boolean = effectivePeriod.isEffectiveOn(date)
}
