package com.lms.domain.model.attendance

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.store.StoreId
import java.time.LocalDate

interface AttendanceRecordRepository {
    fun findById(id: AttendanceRecordId): AttendanceRecord?
    fun findByEmployeeIdAndDate(employeeId: EmployeeId, date: LocalDate): AttendanceRecord?
    fun findByEmployeeIdAndDateRange(
        employeeId: EmployeeId,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<AttendanceRecord>
    fun findByStoreIdAndDateRange(storeId: StoreId, startDate: LocalDate, endDate: LocalDate): List<AttendanceRecord>
    fun save(attendanceRecord: AttendanceRecord): AttendanceRecord
}
