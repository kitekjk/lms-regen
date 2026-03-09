package com.lms.domain.model.leave

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.store.StoreId

interface LeaveRequestRepository {
    fun findById(id: LeaveRequestId): LeaveRequest?
    fun findByEmployeeId(employeeId: EmployeeId): List<LeaveRequest>
    fun findByEmployeeIdAndStatus(employeeId: EmployeeId, status: LeaveStatus): List<LeaveRequest>
    fun findByStoreId(storeId: StoreId): List<LeaveRequest>
    fun findByStatus(status: LeaveStatus): List<LeaveRequest>
    fun save(leaveRequest: LeaveRequest): LeaveRequest
}
