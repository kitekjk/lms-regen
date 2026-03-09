package com.lms.application.attendance

import com.lms.domain.exception.AttendanceException
import com.lms.domain.exception.EmployeeException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.attendance.AttendanceRecord
import com.lms.domain.model.attendance.AttendanceRecordRepository
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.schedule.WorkScheduleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate

data class CheckInCommand(val employeeId: String)

data class AttendanceResult(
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
        fun from(record: AttendanceRecord): AttendanceResult = AttendanceResult(
            id = record.id.value,
            employeeId = record.employeeId.value,
            workScheduleId = record.workScheduleId?.value,
            attendanceDate = record.attendanceDate,
            checkInTime = record.attendanceTime.checkInTime,
            checkOutTime = record.attendanceTime.checkOutTime,
            status = record.status.name,
            note = record.note,
            createdAt = record.createdAt
        )
    }
}

@Service
@Transactional
class CheckInAppService(
    private val attendanceRecordRepository: AttendanceRecordRepository,
    private val workScheduleRepository: WorkScheduleRepository,
    private val employeeRepository: EmployeeRepository
) {
    fun execute(command: CheckInCommand): AttendanceResult {
        val employeeId = EmployeeId(command.employeeId)
        val employee = employeeRepository.findById(employeeId)
            ?: throw EmployeeException(ErrorCode.EMP001)

        if (!employee.isActive) {
            throw EmployeeException(ErrorCode.EMP001, "비활성화된 근로자입니다")
        }

        val today = LocalDate.now()
        if (attendanceRecordRepository.findByEmployeeIdAndDate(employeeId, today) != null) {
            throw AttendanceException(ErrorCode.ATT002)
        }

        val schedule = workScheduleRepository.findByEmployeeIdAndWorkDate(employeeId, today)
        val now = Instant.now()

        val record = AttendanceRecord.checkIn(
            employeeId = employeeId,
            workScheduleId = schedule?.id,
            attendanceDate = today,
            checkInTime = now,
            createdAt = now
        )

        return AttendanceResult.from(attendanceRecordRepository.save(record))
    }
}
