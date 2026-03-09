package com.lms.application.leave

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.leave.LeaveRequestRepository
import com.lms.domain.model.leave.LeaveStatus
import com.lms.domain.model.store.StoreId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class GetLeaveRequestCommand(val employeeId: String?, val storeId: String?, val status: String?)

@Service
@Transactional(readOnly = true)
class GetLeaveRequestAppService(private val leaveRequestRepository: LeaveRequestRepository) {
    fun execute(command: GetLeaveRequestCommand): List<LeaveRequestResult> = when {
        command.employeeId != null && command.status != null -> {
            leaveRequestRepository.findByEmployeeIdAndStatus(
                EmployeeId(command.employeeId),
                LeaveStatus.valueOf(command.status)
            ).map { LeaveRequestResult.from(it) }
        }
        command.employeeId != null -> {
            leaveRequestRepository.findByEmployeeId(EmployeeId(command.employeeId))
                .map { LeaveRequestResult.from(it) }
        }
        command.storeId != null -> {
            leaveRequestRepository.findByStoreId(StoreId(command.storeId))
                .map { LeaveRequestResult.from(it) }
        }
        command.status != null -> {
            leaveRequestRepository.findByStatus(LeaveStatus.valueOf(command.status))
                .map { LeaveRequestResult.from(it) }
        }
        else -> throw IllegalArgumentException("employeeId, storeId, 또는 status가 필요합니다")
    }
}
