package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.schedule.WorkSchedule
import com.lms.domain.model.schedule.WorkScheduleId
import com.lms.domain.model.schedule.WorkScheduleRepository
import com.lms.domain.model.store.StoreId
import com.lms.infrastructure.persistence.entity.JpaWorkSchedule
import com.lms.infrastructure.persistence.repository.SpringDataWorkScheduleRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class WorkScheduleRepositoryImpl(private val springDataWorkScheduleRepository: SpringDataWorkScheduleRepository,) :
    WorkScheduleRepository {

    override fun findById(id: WorkScheduleId): WorkSchedule? =
        springDataWorkScheduleRepository.findByIdOrNull(id.value)?.toDomain()

    override fun findByEmployeeIdAndWorkDate(employeeId: EmployeeId, workDate: LocalDate): WorkSchedule? =
        springDataWorkScheduleRepository
            .findByEmployeeIdAndWorkDate(employeeId.value, workDate)
            ?.toDomain()

    override fun findByEmployeeId(employeeId: EmployeeId): List<WorkSchedule> =
        springDataWorkScheduleRepository.findByEmployeeId(employeeId.value).map { it.toDomain() }

    override fun findByStoreIdAndDateRange(
        storeId: StoreId,
        startDate: LocalDate,
        endDate: LocalDate,
    ): List<WorkSchedule> = springDataWorkScheduleRepository
        .findByStoreIdAndWorkDateBetween(storeId.value, startDate, endDate)
        .map { it.toDomain() }

    override fun save(workSchedule: WorkSchedule): WorkSchedule =
        springDataWorkScheduleRepository.save(JpaWorkSchedule.fromDomain(workSchedule)).toDomain()

    override fun delete(workSchedule: WorkSchedule) {
        springDataWorkScheduleRepository.deleteById(workSchedule.id.value)
    }
}
