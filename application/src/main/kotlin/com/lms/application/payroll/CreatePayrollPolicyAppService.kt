package com.lms.application.payroll

import com.lms.domain.model.payroll.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

data class CreatePayrollPolicyCommand(
    val policyType: String,
    val multiplier: BigDecimal,
    val effectiveFrom: LocalDate,
    val effectiveTo: LocalDate?,
    val description: String?
)

data class PayrollPolicyResult(
    val id: String,
    val policyType: String,
    val multiplier: BigDecimal,
    val effectiveFrom: LocalDate,
    val effectiveTo: LocalDate?,
    val description: String?,
    val createdAt: Instant
) {
    companion object {
        fun from(policy: PayrollPolicy): PayrollPolicyResult = PayrollPolicyResult(
            id = policy.id.value,
            policyType = policy.policyType.name,
            multiplier = policy.multiplier.value,
            effectiveFrom = policy.effectivePeriod.effectiveFrom,
            effectiveTo = policy.effectivePeriod.effectiveTo,
            description = policy.description,
            createdAt = policy.createdAt
        )
    }
}

@Service
@Transactional
class CreatePayrollPolicyAppService(private val payrollPolicyRepository: PayrollPolicyRepository) {
    fun execute(command: CreatePayrollPolicyCommand): PayrollPolicyResult {
        val policy = PayrollPolicy.create(
            policyType = PolicyType.valueOf(command.policyType),
            multiplier = PolicyMultiplier(command.multiplier),
            effectivePeriod = PolicyEffectivePeriod(
                effectiveFrom = command.effectiveFrom,
                effectiveTo = command.effectiveTo
            ),
            description = command.description,
            createdAt = Instant.now()
        )

        return PayrollPolicyResult.from(payrollPolicyRepository.save(policy))
    }
}
