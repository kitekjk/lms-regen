package com.lms.application.schedule

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.schedule.WorkScheduleRepository
import com.lms.domain.model.store.StoreId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

data class GetWorkScheduleCommand(
    val employeeId: String?,
    val storeId: String?,
    val startDate: LocalDate?,
    val endDate: LocalDate?
)

@Service
@Transactional(readOnly = true)
class GetWorkScheduleAppService(private val workScheduleRepository: WorkScheduleRepository) {
    fun execute(command: GetWorkScheduleCommand): List<WorkScheduleResult> = when {
        command.employeeId != null -> {
            workScheduleRepository.findByEmployeeId(EmployeeId(command.employeeId))
                .map { WorkScheduleResult.from(it) }
        }
        command.storeId != null && command.startDate != null && command.endDate != null -> {
            workScheduleRepository.findByStoreIdAndDateRange(
                StoreId(command.storeId),
                command.startDate,
                command.endDate
            ).map { WorkScheduleResult.from(it) }
        }
        else -> throw IllegalArgumentException("employeeId 또는 storeId+startDate+endDate가 필요합니다")
    }
}
