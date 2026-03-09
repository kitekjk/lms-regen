package com.lms.application.schedule

import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.WorkScheduleException
import com.lms.domain.model.schedule.WorkScheduleId
import com.lms.domain.model.schedule.WorkScheduleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class DeleteWorkScheduleCommand(val scheduleId: String)

@Service
@Transactional
class DeleteWorkScheduleAppService(private val workScheduleRepository: WorkScheduleRepository) {
    fun execute(command: DeleteWorkScheduleCommand) {
        val schedule = workScheduleRepository.findById(WorkScheduleId(command.scheduleId))
            ?: throw WorkScheduleException(ErrorCode.SCH001)

        if (schedule.isConfirmed) {
            throw WorkScheduleException(ErrorCode.SCH005)
        }

        workScheduleRepository.delete(schedule)
    }
}
