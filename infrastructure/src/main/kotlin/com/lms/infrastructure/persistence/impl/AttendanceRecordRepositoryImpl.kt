package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.attendance.AttendanceRecord
import com.lms.domain.model.attendance.AttendanceRecordId
import com.lms.domain.model.attendance.AttendanceRecordRepository
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.store.StoreId
import com.lms.infrastructure.persistence.entity.JpaAttendanceRecord
import com.lms.infrastructure.persistence.repository.SpringDataAttendanceRecordRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class AttendanceRecordRepositoryImpl(
    private val springDataAttendanceRecordRepository: SpringDataAttendanceRecordRepository,
) : AttendanceRecordRepository {

    override fun findById(id: AttendanceRecordId): AttendanceRecord? =
        springDataAttendanceRecordRepository.findByIdOrNull(id.value)?.toDomain()

    override fun findByEmployeeIdAndDate(employeeId: EmployeeId, date: LocalDate): AttendanceRecord? =
        springDataAttendanceRecordRepository
            .findByEmployeeIdAndAttendanceDate(employeeId.value, date)
            ?.toDomain()

    override fun findByEmployeeIdAndDateRange(
        employeeId: EmployeeId,
        startDate: LocalDate,
        endDate: LocalDate,
    ): List<AttendanceRecord> = springDataAttendanceRecordRepository
        .findByEmployeeIdAndAttendanceDateBetween(employeeId.value, startDate, endDate)
        .map { it.toDomain() }

    override fun findByStoreIdAndDateRange(
        storeId: StoreId,
        startDate: LocalDate,
        endDate: LocalDate,
    ): List<AttendanceRecord> = springDataAttendanceRecordRepository
        .findByStoreIdAndDateRange(storeId.value, startDate, endDate)
        .map { it.toDomain() }

    override fun save(attendanceRecord: AttendanceRecord): AttendanceRecord = springDataAttendanceRecordRepository
        .save(JpaAttendanceRecord.fromDomain(attendanceRecord))
        .toDomain()
}
