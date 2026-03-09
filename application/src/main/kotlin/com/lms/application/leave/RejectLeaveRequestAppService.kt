package com.lms.application.leave

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.LeaveException
import com.lms.domain.model.leave.LeaveRequestId
import com.lms.domain.model.leave.LeaveRequestRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class RejectLeaveRequestCommand(val leaveRequestId: String, val rejectionReason: String)

@Service
@Transactional
class RejectLeaveRequestAppService(private val leaveRequestRepository: LeaveRequestRepository) {
    fun execute(command: RejectLeaveRequestCommand, context: DomainContext): LeaveRequestResult {
        val request = leaveRequestRepository.findById(LeaveRequestId(command.leaveRequestId))
            ?: throw LeaveException(ErrorCode.LEAVE001)

        val rejected = request.reject(context, command.rejectionReason)
        return LeaveRequestResult.from(leaveRequestRepository.save(rejected))
    }
}
