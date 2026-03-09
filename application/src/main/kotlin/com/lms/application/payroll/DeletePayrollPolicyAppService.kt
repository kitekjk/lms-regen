package com.lms.application.payroll

import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.PayrollPolicyException
import com.lms.domain.model.payroll.PayrollPolicyId
import com.lms.domain.model.payroll.PayrollPolicyRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class DeletePayrollPolicyCommand(val policyId: String)

@Service
@Transactional
class DeletePayrollPolicyAppService(private val payrollPolicyRepository: PayrollPolicyRepository) {
    fun execute(command: DeletePayrollPolicyCommand) {
        val policy = payrollPolicyRepository.findById(PayrollPolicyId(command.policyId))
            ?: throw PayrollPolicyException(ErrorCode.PAYROLL_POLICY001)
        payrollPolicyRepository.delete(policy)
    }
}
