package com.lms.application.leave

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.LeaveException
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.leave.LeaveRequestId
import com.lms.domain.model.leave.LeaveRequestRepository
import com.lms.domain.model.leave.LeaveType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

data class ApproveLeaveRequestCommand(val leaveRequestId: String)

@Service
@Transactional
class ApproveLeaveRequestAppService(
    private val leaveRequestRepository: LeaveRequestRepository,
    private val employeeRepository: EmployeeRepository
) {
    fun execute(command: ApproveLeaveRequestCommand, context: DomainContext): LeaveRequestResult {
        val request = leaveRequestRepository.findById(LeaveRequestId(command.leaveRequestId))
            ?: throw LeaveException(ErrorCode.LEAVE001)

        val approved = request.approve(context)
        leaveRequestRepository.save(approved)

        if (approved.leaveType == LeaveType.ANNUAL) {
            val employee = employeeRepository.findById(approved.employeeId)
            if (employee != null) {
                val days = BigDecimal.valueOf(approved.leavePeriod.dayCount())
                employeeRepository.save(employee.deductLeave(context, days))
            }
        }

        return LeaveRequestResult.from(approved)
    }
}
