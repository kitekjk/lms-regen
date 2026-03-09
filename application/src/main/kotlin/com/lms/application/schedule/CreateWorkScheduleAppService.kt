package com.lms.application.schedule

import com.lms.domain.exception.EmployeeException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.WorkScheduleException
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.schedule.*
import com.lms.domain.model.store.StoreId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

data class CreateWorkScheduleCommand(
    val employeeId: String,
    val storeId: String,
    val workDate: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime
)

data class WorkScheduleResult(
    val id: String,
    val employeeId: String,
    val storeId: String,
    val workDate: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val isConfirmed: Boolean,
    val createdAt: Instant
) {
    companion object {
        fun from(schedule: WorkSchedule): WorkScheduleResult = WorkScheduleResult(
            id = schedule.id.value,
            employeeId = schedule.employeeId.value,
            storeId = schedule.storeId.value,
            workDate = schedule.workDate.value,
            startTime = schedule.workTime.startTime,
            endTime = schedule.workTime.endTime,
            isConfirmed = schedule.isConfirmed,
            createdAt = schedule.createdAt
        )
    }
}

@Service
@Transactional
class CreateWorkScheduleAppService(
    private val workScheduleRepository: WorkScheduleRepository,
    private val employeeRepository: EmployeeRepository
) {
    fun execute(command: CreateWorkScheduleCommand): WorkScheduleResult {
        val employeeId = EmployeeId(command.employeeId)
        employeeRepository.findById(employeeId)
            ?: throw EmployeeException(ErrorCode.EMP001)

        if (workScheduleRepository.findByEmployeeIdAndWorkDate(employeeId, command.workDate) != null) {
            throw WorkScheduleException(ErrorCode.SCH003)
        }

        val schedule = WorkSchedule.create(
            employeeId = employeeId,
            storeId = StoreId(command.storeId),
            workDate = WorkDate(command.workDate),
            workTime = WorkTime(startTime = command.startTime, endTime = command.endTime),
            createdAt = Instant.now()
        )

        return WorkScheduleResult.from(workScheduleRepository.save(schedule))
    }
}
