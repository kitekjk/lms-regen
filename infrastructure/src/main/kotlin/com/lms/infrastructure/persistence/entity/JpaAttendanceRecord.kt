package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.attendance.AttendanceRecord
import com.lms.domain.model.attendance.AttendanceRecordId
import com.lms.domain.model.attendance.AttendanceStatus
import com.lms.domain.model.attendance.AttendanceTime
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.schedule.WorkScheduleId
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(name = "attendance_records")
class JpaAttendanceRecord(
    @Id
    @Column(name = "attendance_record_id")
    val attendanceRecordId: String = "",

    @Column(name = "employee_id", nullable = false)
    val employeeId: String = "",

    @Column(name = "work_schedule_id")
    val workScheduleId: String? = null,

    @Column(name = "attendance_date", nullable = false)
    val attendanceDate: LocalDate = LocalDate.now(),

    @Column(name = "check_in_time", nullable = false)
    val checkInTime: Instant = Instant.now(),

    @Column(name = "check_out_time")
    val checkOutTime: Instant? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    val status: AttendanceStatus = AttendanceStatus.PENDING,

    @Column(name = "note")
    val note: String? = null,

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

    fun toDomain(): AttendanceRecord = AttendanceRecord.reconstruct(
        id = AttendanceRecordId(attendanceRecordId),
        employeeId = EmployeeId(employeeId),
        workScheduleId = workScheduleId?.let { WorkScheduleId(it) },
        attendanceDate = attendanceDate,
        attendanceTime = AttendanceTime(
            checkInTime = checkInTime,
            checkOutTime = checkOutTime,
        ),
        status = status,
        note = note,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(record: AttendanceRecord): JpaAttendanceRecord = JpaAttendanceRecord(
            attendanceRecordId = record.id.value,
            employeeId = record.employeeId.value,
            workScheduleId = record.workScheduleId?.value,
            attendanceDate = record.attendanceDate,
            checkInTime = record.attendanceTime.checkInTime,
            checkOutTime = record.attendanceTime.checkOutTime,
            status = record.status,
            note = record.note,
            createdAt = record.createdAt,
        )
    }
}
