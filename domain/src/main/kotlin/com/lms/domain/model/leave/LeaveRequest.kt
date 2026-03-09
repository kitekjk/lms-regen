package com.lms.domain.model.leave

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.LeaveException
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.user.UserId
import java.time.Instant

data class LeaveRequest private constructor(
    val id: LeaveRequestId,
    val employeeId: EmployeeId,
    val leaveType: LeaveType,
    val leavePeriod: LeavePeriod,
    val status: LeaveStatus,
    val reason: String?,
    val approvedBy: UserId?,
    val approvedAt: Instant?,
    val rejectionReason: String?,
    val createdAt: Instant
) {
    companion object {
        fun create(
            employeeId: EmployeeId,
            leaveType: LeaveType,
            leavePeriod: LeavePeriod,
            reason: String?,
            createdAt: Instant
        ): LeaveRequest = LeaveRequest(
            id = LeaveRequestId.generate(),
            employeeId = employeeId,
            leaveType = leaveType,
            leavePeriod = leavePeriod,
            status = LeaveStatus.PENDING,
            reason = reason,
            approvedBy = null,
            approvedAt = null,
            rejectionReason = null,
            createdAt = createdAt
        )

        fun reconstruct(
            id: LeaveRequestId,
            employeeId: EmployeeId,
            leaveType: LeaveType,
            leavePeriod: LeavePeriod,
            status: LeaveStatus,
            reason: String?,
            approvedBy: UserId?,
            approvedAt: Instant?,
            rejectionReason: String?,
            createdAt: Instant
        ): LeaveRequest = LeaveRequest(
            id = id,
            employeeId = employeeId,
            leaveType = leaveType,
            leavePeriod = leavePeriod,
            status = status,
            reason = reason,
            approvedBy = approvedBy,
            approvedAt = approvedAt,
            rejectionReason = rejectionReason,
            createdAt = createdAt
        )
    }

    fun approve(context: DomainContext): LeaveRequest {
        if (status != LeaveStatus.PENDING) {
            throw LeaveException(ErrorCode.LEAVE002)
        }
        return copy(
            status = LeaveStatus.APPROVED,
            approvedBy = UserId(context.userId),
            approvedAt = context.requestedAt
        )
    }

    fun reject(context: DomainContext, rejectionReason: String): LeaveRequest {
        if (status != LeaveStatus.PENDING) {
            throw LeaveException(ErrorCode.LEAVE003)
        }
        if (rejectionReason.isBlank()) {
            throw LeaveException(ErrorCode.LEAVE005)
        }
        return copy(
            status = LeaveStatus.REJECTED,
            approvedBy = UserId(context.userId),
            approvedAt = context.requestedAt,
            rejectionReason = rejectionReason
        )
    }

    fun cancel(context: DomainContext): LeaveRequest {
        if (status != LeaveStatus.PENDING && status != LeaveStatus.APPROVED) {
            throw LeaveException(ErrorCode.LEAVE004)
        }
        return copy(status = LeaveStatus.CANCELLED)
    }
}
