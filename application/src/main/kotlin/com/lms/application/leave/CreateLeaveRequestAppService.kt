package com.lms.application.leave

import com.lms.domain.exception.EmployeeException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.leave.*
import com.lms.domain.service.LeavePolicyService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate

data class CreateLeaveRequestCommand(
    val employeeId: String,
    val leaveType: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val reason: String?
)

data class LeaveRequestResult(
    val id: String,
    val employeeId: String,
    val leaveType: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val status: String,
    val reason: String?,
    val approvedBy: String?,
    val approvedAt: Instant?,
    val rejectionReason: String?,
    val createdAt: Instant
) {
    companion object {
        fun from(request: LeaveRequest): LeaveRequestResult = LeaveRequestResult(
            id = request.id.value,
            employeeId = request.employeeId.value,
            leaveType = request.leaveType.name,
            startDate = request.leavePeriod.startDate,
            endDate = request.leavePeriod.endDate,
            status = request.status.name,
            reason = request.reason,
            approvedBy = request.approvedBy?.value,
            approvedAt = request.approvedAt,
            rejectionReason = request.rejectionReason,
            createdAt = request.createdAt
        )
    }
}

@Service
@Transactional
class CreateLeaveRequestAppService(
    private val leaveRequestRepository: LeaveRequestRepository,
    private val employeeRepository: EmployeeRepository,
    private val leavePolicyService: LeavePolicyService
) {
    fun execute(command: CreateLeaveRequestCommand): LeaveRequestResult {
        val employeeId = EmployeeId(command.employeeId)
        val employee = employeeRepository.findById(employeeId)
            ?: throw EmployeeException(ErrorCode.EMP001)

        val leaveType = LeaveType.valueOf(command.leaveType)
        val leavePeriod = LeavePeriod(command.startDate, command.endDate)
        val existingRequests = leaveRequestRepository.findByEmployeeId(employeeId)

        leavePolicyService.validate(
            employee = employee,
            leavePeriod = leavePeriod,
            leaveType = leaveType,
            existingRequests = existingRequests,
            today = LocalDate.now()
        )

        val request = LeaveRequest.create(
            employeeId = employeeId,
            leaveType = leaveType,
            leavePeriod = leavePeriod,
            reason = command.reason,
            createdAt = Instant.now()
        )

        return LeaveRequestResult.from(leaveRequestRepository.save(request))
    }
}
