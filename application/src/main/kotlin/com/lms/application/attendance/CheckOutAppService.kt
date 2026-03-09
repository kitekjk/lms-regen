package com.lms.application.attendance

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.AttendanceException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.attendance.AttendanceRecordRepository
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.schedule.WorkScheduleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate

data class CheckOutCommand(val employeeId: String)

@Service
@Transactional
class CheckOutAppService(
    private val attendanceRecordRepository: AttendanceRecordRepository,
    private val workScheduleRepository: WorkScheduleRepository
) {
    fun execute(command: CheckOutCommand): AttendanceResult {
        val employeeId = EmployeeId(command.employeeId)
        val today = LocalDate.now()

        val record = attendanceRecordRepository.findByEmployeeIdAndDate(employeeId, today)
            ?: throw AttendanceException(ErrorCode.ATT003)

        val schedule = record.workScheduleId?.let {
            workScheduleRepository.findById(it)
        }

        val now = Instant.now()
        val context = DomainContext(
            userId = command.employeeId,
            userName = "",
            requestedAt = now
        )

        val updatedRecord = record.checkOut(context, now, schedule)
        return AttendanceResult.from(attendanceRecordRepository.save(updatedRecord))
    }
}
