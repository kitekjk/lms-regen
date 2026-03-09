package com.lms.application.leave

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.LeaveException
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.leave.LeaveRequestId
import com.lms.domain.model.leave.LeaveRequestRepository
import com.lms.domain.model.leave.LeaveStatus
import com.lms.domain.model.leave.LeaveType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

data class CancelLeaveRequestCommand(val leaveRequestId: String)

@Service
@Transactional
class CancelLeaveRequestAppService(
    private val leaveRequestRepository: LeaveRequestRepository,
    private val employeeRepository: EmployeeRepository
) {
    fun execute(command: CancelLeaveRequestCommand, context: DomainContext): LeaveRequestResult {
        val request = leaveRequestRepository.findById(LeaveRequestId(command.leaveRequestId))
            ?: throw LeaveException(ErrorCode.LEAVE001)

        val wasApproved = request.status == LeaveStatus.APPROVED
        val cancelled = request.cancel(context)
        leaveRequestRepository.save(cancelled)

        if (wasApproved && cancelled.leaveType == LeaveType.ANNUAL) {
            val employee = employeeRepository.findById(cancelled.employeeId)
            if (employee != null) {
                val days = BigDecimal.valueOf(cancelled.leavePeriod.dayCount())
                employeeRepository.save(employee.restoreLeave(context, days))
            }
        }

        return LeaveRequestResult.from(cancelled)
    }
}
