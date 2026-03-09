package com.lms.domain.model.attendance

import com.lms.domain.common.DomainContext
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.schedule.WorkSchedule
import com.lms.domain.model.schedule.WorkScheduleId
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

data class AttendanceRecord private constructor(
    val id: AttendanceRecordId,
    val employeeId: EmployeeId,
    val workScheduleId: WorkScheduleId?,
    val attendanceDate: LocalDate,
    val attendanceTime: AttendanceTime,
    val status: AttendanceStatus,
    val note: String?,
    val createdAt: Instant
) {
    companion object {
        private const val LATE_TOLERANCE_MINUTES = 10L

        fun checkIn(
            employeeId: EmployeeId,
            workScheduleId: WorkScheduleId?,
            attendanceDate: LocalDate,
            checkInTime: Instant,
            createdAt: Instant
        ): AttendanceRecord = AttendanceRecord(
            id = AttendanceRecordId.generate(),
            employeeId = employeeId,
            workScheduleId = workScheduleId,
            attendanceDate = attendanceDate,
            attendanceTime = AttendanceTime(checkInTime = checkInTime, checkOutTime = null),
            status = AttendanceStatus.PENDING,
            note = null,
            createdAt = createdAt
        )

        fun reconstruct(
            id: AttendanceRecordId,
            employeeId: EmployeeId,
            workScheduleId: WorkScheduleId?,
            attendanceDate: LocalDate,
            attendanceTime: AttendanceTime,
            status: AttendanceStatus,
            note: String?,
            createdAt: Instant
        ): AttendanceRecord = AttendanceRecord(
            id = id,
            employeeId = employeeId,
            workScheduleId = workScheduleId,
            attendanceDate = attendanceDate,
            attendanceTime = attendanceTime,
            status = status,
            note = note,
            createdAt = createdAt
        )
    }

    fun checkOut(context: DomainContext, checkOutTime: Instant, workSchedule: WorkSchedule?): AttendanceRecord {
        val updatedTime = attendanceTime.copy(checkOutTime = checkOutTime)
        val evaluatedStatus = evaluateStatus(updatedTime, workSchedule)
        return copy(
            attendanceTime = updatedTime,
            status = evaluatedStatus
        )
    }

    fun adjust(
        context: DomainContext,
        adjustedCheckInTime: Instant,
        adjustedCheckOutTime: Instant?,
        reason: String
    ): AttendanceRecord = copy(
        attendanceTime = AttendanceTime(
            checkInTime = adjustedCheckInTime,
            checkOutTime = adjustedCheckOutTime
        ),
        note = reason
    )

    private fun evaluateStatus(time: AttendanceTime, workSchedule: WorkSchedule?): AttendanceStatus {
        if (workSchedule == null) return AttendanceStatus.NORMAL
        if (time.checkOutTime == null) return AttendanceStatus.PENDING

        val checkInLocal = LocalTime.ofInstant(time.checkInTime, ZoneOffset.UTC)
        val checkOutLocal = LocalTime.ofInstant(time.checkOutTime, ZoneOffset.UTC)
        val scheduleStart = workSchedule.workTime.startTime
        val scheduleEnd = workSchedule.workTime.endTime

        val isLate = checkInLocal.isAfter(scheduleStart.plusMinutes(LATE_TOLERANCE_MINUTES))
        val isEarlyLeave = checkOutLocal.isBefore(scheduleEnd)

        return when {
            isLate -> AttendanceStatus.LATE
            isEarlyLeave -> AttendanceStatus.EARLY_LEAVE
            else -> AttendanceStatus.NORMAL
        }
    }
}
