package com.lms.domain.model.schedule

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.WorkScheduleException
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.store.StoreId
import java.time.Instant

data class WorkSchedule private constructor(
    val id: WorkScheduleId,
    val employeeId: EmployeeId,
    val storeId: StoreId,
    val workDate: WorkDate,
    val workTime: WorkTime,
    val isConfirmed: Boolean,
    val createdAt: Instant
) {
    companion object {
        fun create(
            employeeId: EmployeeId,
            storeId: StoreId,
            workDate: WorkDate,
            workTime: WorkTime,
            createdAt: Instant
        ): WorkSchedule = WorkSchedule(
            id = WorkScheduleId.generate(),
            employeeId = employeeId,
            storeId = storeId,
            workDate = workDate,
            workTime = workTime,
            isConfirmed = false,
            createdAt = createdAt
        )

        fun reconstruct(
            id: WorkScheduleId,
            employeeId: EmployeeId,
            storeId: StoreId,
            workDate: WorkDate,
            workTime: WorkTime,
            isConfirmed: Boolean,
            createdAt: Instant
        ): WorkSchedule = WorkSchedule(
            id = id,
            employeeId = employeeId,
            storeId = storeId,
            workDate = workDate,
            workTime = workTime,
            isConfirmed = isConfirmed,
            createdAt = createdAt
        )
    }

    fun updateTime(context: DomainContext, workDate: WorkDate?, workTime: WorkTime?): WorkSchedule {
        if (isConfirmed) {
            throw WorkScheduleException(ErrorCode.SCH002)
        }
        return copy(
            workDate = workDate ?: this.workDate,
            workTime = workTime ?: this.workTime
        )
    }

    fun confirm(context: DomainContext): WorkSchedule = copy(isConfirmed = true)
}
