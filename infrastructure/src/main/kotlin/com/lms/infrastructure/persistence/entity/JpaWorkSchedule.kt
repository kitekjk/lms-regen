package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.schedule.WorkDate
import com.lms.domain.model.schedule.WorkSchedule
import com.lms.domain.model.schedule.WorkScheduleId
import com.lms.domain.model.schedule.WorkTime
import com.lms.domain.model.store.StoreId
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

@Entity
@Table(name = "work_schedules")
class JpaWorkSchedule(
    @Id
    @Column(name = "work_schedule_id")
    val workScheduleId: String = "",

    @Column(name = "employee_id", nullable = false)
    val employeeId: String = "",

    @Column(name = "store_id", nullable = false)
    val storeId: String = "",

    @Column(name = "work_date", nullable = false)
    val workDate: LocalDate = LocalDate.now(),

    @Column(name = "start_time", nullable = false)
    val startTime: LocalTime = LocalTime.of(9, 0),

    @Column(name = "end_time", nullable = false)
    val endTime: LocalTime = LocalTime.of(18, 0),

    @Column(name = "is_confirmed", nullable = false)
    val isConfirmed: Boolean = false,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
) {
    @PrePersist
    fun onPrePersist() {
        updatedAt = Instant.now()
    }

    @PreUpdate
    fun onPreUpdate() {
        updatedAt = Instant.now()
    }

    fun toDomain(): WorkSchedule = WorkSchedule.reconstruct(
        id = WorkScheduleId(workScheduleId),
        employeeId = EmployeeId(employeeId),
        storeId = StoreId(storeId),
        workDate = WorkDate(workDate),
        workTime = WorkTime(startTime = startTime, endTime = endTime),
        isConfirmed = isConfirmed,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(schedule: WorkSchedule): JpaWorkSchedule = JpaWorkSchedule(
            workScheduleId = schedule.id.value,
            employeeId = schedule.employeeId.value,
            storeId = schedule.storeId.value,
            workDate = schedule.workDate.value,
            startTime = schedule.workTime.startTime,
            endTime = schedule.workTime.endTime,
            isConfirmed = schedule.isConfirmed,
            createdAt = schedule.createdAt,
        )
    }
}
