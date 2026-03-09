package com.lms.interfaces.web.dto

import com.lms.application.attendance.AttendanceResult
import jakarta.validation.constraints.NotBlank
import java.time.Instant
import java.time.LocalDate

data class CheckInRequest(
    @field:NotBlank(message = "근로자 ID는 필수입니다")
    val employeeId: String
)

data class CheckOutRequest(
    @field:NotBlank(message = "근로자 ID는 필수입니다")
    val employeeId: String
)

data class AdjustAttendanceRequest(
    val checkInTime: Instant,
    val checkOutTime: Instant?,
    @field:NotBlank(message = "사유는 필수입니다")
    val reason: String
)

data class AttendanceRecordResponse(
    val id: String,
    val employeeId: String,
    val workScheduleId: String?,
    val attendanceDate: LocalDate,
    val checkInTime: Instant,
    val checkOutTime: Instant?,
    val status: String,
    val note: String?,
    val createdAt: Instant
) {
    companion object {
        fun from(result: AttendanceResult) = AttendanceRecordResponse(
            id = result.id,
            employeeId = result.employeeId,
            workScheduleId = result.workScheduleId,
            attendanceDate = result.attendanceDate,
            checkInTime = result.checkInTime,
            checkOutTime = result.checkOutTime,
            status = result.status,
            note = result.note,
            createdAt = result.createdAt
        )
    }
}
