package com.lms.application.attendance

import com.lms.domain.model.attendance.AttendanceRecordRepository
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.store.StoreId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

data class GetAttendanceCommand(
    val employeeId: String?,
    val storeId: String?,
    val startDate: LocalDate,
    val endDate: LocalDate
)

@Service
@Transactional(readOnly = true)
class GetAttendanceAppService(private val attendanceRecordRepository: AttendanceRecordRepository) {
    fun execute(command: GetAttendanceCommand): List<AttendanceResult> = when {
        command.employeeId != null -> {
            attendanceRecordRepository.findByEmployeeIdAndDateRange(
                EmployeeId(command.employeeId),
                command.startDate,
                command.endDate
            ).map { AttendanceResult.from(it) }
        }
        command.storeId != null -> {
            attendanceRecordRepository.findByStoreIdAndDateRange(
                StoreId(command.storeId),
                command.startDate,
                command.endDate
            ).map { AttendanceResult.from(it) }
        }
        else -> throw IllegalArgumentException("employeeId 또는 storeId가 필요합니다")
    }
}
