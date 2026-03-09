package com.lms.application.schedule

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.WorkScheduleException
import com.lms.domain.model.schedule.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalTime

data class UpdateWorkScheduleCommand(
    val scheduleId: String,
    val workDate: LocalDate?,
    val startTime: LocalTime?,
    val endTime: LocalTime?
)

@Service
@Transactional
class UpdateWorkScheduleAppService(private val workScheduleRepository: WorkScheduleRepository) {
    fun execute(command: UpdateWorkScheduleCommand, context: DomainContext): WorkScheduleResult {
        val schedule = workScheduleRepository.findById(WorkScheduleId(command.scheduleId))
            ?: throw WorkScheduleException(ErrorCode.SCH001)

        val newWorkDate = command.workDate?.let { WorkDate(it) }
        val newWorkTime = if (command.startTime != null || command.endTime != null) {
            WorkTime(
                startTime = command.startTime ?: schedule.workTime.startTime,
                endTime = command.endTime ?: schedule.workTime.endTime
            )
        } else {
            null
        }

        val updated = schedule.updateTime(context, newWorkDate, newWorkTime)
        return WorkScheduleResult.from(workScheduleRepository.save(updated))
    }
}
