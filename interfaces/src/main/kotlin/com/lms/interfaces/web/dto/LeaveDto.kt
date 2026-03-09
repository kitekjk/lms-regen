package com.lms.interfaces.web.dto

import com.lms.application.leave.LeaveRequestResult
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.time.LocalDate

data class CreateLeaveRequestRequest(
    @field:NotBlank(message = "근로자 ID는 필수입니다")
    val employeeId: String,
    @field:NotBlank(message = "휴가 유형은 필수입니다")
    val leaveType: String,
    @field:NotNull(message = "시작일은 필수입니다")
    val startDate: LocalDate,
    @field:NotNull(message = "종료일은 필수입니다")
    val endDate: LocalDate,
    val reason: String?
)

data class RejectLeaveRequestRequest(
    @field:NotBlank(message = "거부 사유는 필수입니다")
    val rejectionReason: String
)

data class LeaveRequestResponse(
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
        fun from(result: LeaveRequestResult) = LeaveRequestResponse(
            id = result.id,
            employeeId = result.employeeId,
            leaveType = result.leaveType,
            startDate = result.startDate,
            endDate = result.endDate,
            status = result.status,
            reason = result.reason,
            approvedBy = result.approvedBy,
            approvedAt = result.approvedAt,
            rejectionReason = result.rejectionReason,
            createdAt = result.createdAt
        )
    }
}
