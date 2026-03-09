package com.lms.application.payroll

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.PayrollPolicyException
import com.lms.domain.model.payroll.PayrollPolicyId
import com.lms.domain.model.payroll.PayrollPolicyRepository
import com.lms.domain.model.payroll.PolicyMultiplier
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

data class UpdatePayrollPolicyCommand(val policyId: String, val multiplier: BigDecimal?, val effectiveTo: LocalDate?)

@Service
@Transactional
class UpdatePayrollPolicyAppService(private val payrollPolicyRepository: PayrollPolicyRepository) {
    fun execute(command: UpdatePayrollPolicyCommand, context: DomainContext): PayrollPolicyResult {
        var policy = payrollPolicyRepository.findById(PayrollPolicyId(command.policyId))
            ?: throw PayrollPolicyException(ErrorCode.PAYROLL_POLICY001)

        if (command.multiplier != null) {
            policy = policy.updateMultiplier(context, PolicyMultiplier(command.multiplier))
        }
        if (command.effectiveTo != null) {
            policy = policy.updateEffectiveTo(context, command.effectiveTo)
        }

        return PayrollPolicyResult.from(payrollPolicyRepository.save(policy))
    }
}
