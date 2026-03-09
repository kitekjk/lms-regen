package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.leave.LeavePeriod
import com.lms.domain.model.leave.LeaveRequest
import com.lms.domain.model.leave.LeaveRequestId
import com.lms.domain.model.leave.LeaveStatus
import com.lms.domain.model.leave.LeaveType
import com.lms.domain.model.user.UserId
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(name = "leave_requests")
class JpaLeaveRequest(
    @Id
    @Column(name = "leave_request_id")
    val leaveRequestId: String = "",

    @Column(name = "employee_id", nullable = false)
    val employeeId: String = "",

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false)
    val leaveType: LeaveType = LeaveType.ANNUAL,

    @Column(name = "start_date", nullable = false)
    val startDate: LocalDate = LocalDate.now(),

    @Column(name = "end_date", nullable = false)
    val endDate: LocalDate = LocalDate.now(),

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    val status: LeaveStatus = LeaveStatus.PENDING,

    @Column(name = "reason")
    val reason: String? = null,

    @Column(name = "approved_by")
    val approvedBy: String? = null,

    @Column(name = "approved_at")
    val approvedAt: Instant? = null,

    @Column(name = "rejection_reason")
    val rejectionReason: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
) {
    @PrePersist
    fun onPrePersist() {
        updatedAt = Instant.now()
    }

    @PreUpdate
    fun onPreUpdate() {
        updatedAt = Instant.now()
    }

    fun toDomain(): LeaveRequest = LeaveRequest.reconstruct(
        id = LeaveRequestId(leaveRequestId),
        employeeId = EmployeeId(employeeId),
        leaveType = leaveType,
        leavePeriod = LeavePeriod(startDate = startDate, endDate = endDate),
        status = status,
        reason = reason,
        approvedBy = approvedBy?.let { UserId(it) },
        approvedAt = approvedAt,
        rejectionReason = rejectionReason,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(request: LeaveRequest): JpaLeaveRequest = JpaLeaveRequest(
            leaveRequestId = request.id.value,
            employeeId = request.employeeId.value,
            leaveType = request.leaveType,
            startDate = request.leavePeriod.startDate,
            endDate = request.leavePeriod.endDate,
            status = request.status,
            reason = request.reason,
            approvedBy = request.approvedBy?.value,
            approvedAt = request.approvedAt,
            rejectionReason = request.rejectionReason,
            createdAt = request.createdAt,
        )
    }
}
