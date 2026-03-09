package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.leave.LeaveRequest
import com.lms.domain.model.leave.LeaveRequestId
import com.lms.domain.model.leave.LeaveRequestRepository
import com.lms.domain.model.leave.LeaveStatus
import com.lms.domain.model.store.StoreId
import com.lms.infrastructure.persistence.entity.JpaLeaveRequest
import com.lms.infrastructure.persistence.repository.SpringDataLeaveRequestRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class LeaveRequestRepositoryImpl(private val springDataLeaveRequestRepository: SpringDataLeaveRequestRepository,) :
    LeaveRequestRepository {

    override fun findById(id: LeaveRequestId): LeaveRequest? =
        springDataLeaveRequestRepository.findByIdOrNull(id.value)?.toDomain()

    override fun findByEmployeeId(employeeId: EmployeeId): List<LeaveRequest> =
        springDataLeaveRequestRepository.findByEmployeeId(employeeId.value).map { it.toDomain() }

    override fun findByEmployeeIdAndStatus(employeeId: EmployeeId, status: LeaveStatus): List<LeaveRequest> =
        springDataLeaveRequestRepository
            .findByEmployeeIdAndStatus(employeeId.value, status)
            .map { it.toDomain() }

    override fun findByStoreId(storeId: StoreId): List<LeaveRequest> =
        springDataLeaveRequestRepository.findByStoreId(storeId.value).map { it.toDomain() }

    override fun findByStatus(status: LeaveStatus): List<LeaveRequest> =
        springDataLeaveRequestRepository.findByStatus(status).map { it.toDomain() }

    override fun save(leaveRequest: LeaveRequest): LeaveRequest =
        springDataLeaveRequestRepository.save(JpaLeaveRequest.fromDomain(leaveRequest)).toDomain()
}
