package com.lms.domain.model.schedule

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.store.StoreId
import java.time.LocalDate

interface WorkScheduleRepository {
    fun findById(id: WorkScheduleId): WorkSchedule?
    fun findByEmployeeIdAndWorkDate(employeeId: EmployeeId, workDate: LocalDate): WorkSchedule?
    fun findByEmployeeId(employeeId: EmployeeId): List<WorkSchedule>
    fun findByStoreIdAndDateRange(storeId: StoreId, startDate: LocalDate, endDate: LocalDate): List<WorkSchedule>
    fun save(workSchedule: WorkSchedule): WorkSchedule
    fun delete(workSchedule: WorkSchedule)
}
