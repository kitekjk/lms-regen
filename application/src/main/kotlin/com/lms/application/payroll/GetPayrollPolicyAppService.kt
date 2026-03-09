package com.lms.application.payroll

import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.PayrollPolicyException
import com.lms.domain.model.payroll.PayrollPolicyId
import com.lms.domain.model.payroll.PayrollPolicyRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class GetPayrollPolicyCommand(val policyId: String?)

@Service
@Transactional(readOnly = true)
class GetPayrollPolicyAppService(private val payrollPolicyRepository: PayrollPolicyRepository) {
    fun execute(command: GetPayrollPolicyCommand): List<PayrollPolicyResult> = if (command.policyId != null) {
        val policy = payrollPolicyRepository.findById(PayrollPolicyId(command.policyId))
            ?: throw PayrollPolicyException(ErrorCode.PAYROLL_POLICY001)
        listOf(PayrollPolicyResult.from(policy))
    } else {
        payrollPolicyRepository.findAll().map { PayrollPolicyResult.from(it) }
    }
}
