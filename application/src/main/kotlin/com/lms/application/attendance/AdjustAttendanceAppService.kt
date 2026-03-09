package com.lms.application.attendance

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.AttendanceException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.attendance.AttendanceRecordId
import com.lms.domain.model.attendance.AttendanceRecordRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

data class AdjustAttendanceCommand(
    val attendanceId: String,
    val checkInTime: Instant,
    val checkOutTime: Instant?,
    val reason: String
)

@Service
@Transactional
class AdjustAttendanceAppService(private val attendanceRecordRepository: AttendanceRecordRepository) {
    fun execute(command: AdjustAttendanceCommand, context: DomainContext): AttendanceResult {
        val record = attendanceRecordRepository.findById(AttendanceRecordId(command.attendanceId))
            ?: throw AttendanceException(ErrorCode.ATT001)

        val adjusted = record.adjust(
            context = context,
            adjustedCheckInTime = command.checkInTime,
            adjustedCheckOutTime = command.checkOutTime,
            reason = command.reason
        )

        return AttendanceResult.from(attendanceRecordRepository.save(adjusted))
    }
}
