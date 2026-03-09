package com.lms.infrastructure.persistence.repository

import com.lms.domain.model.leave.LeaveStatus
import com.lms.infrastructure.persistence.entity.JpaLeaveRequest
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface SpringDataLeaveRequestRepository : JpaRepository<JpaLeaveRequest, String> {
    fun findByEmployeeId(employeeId: String): List<JpaLeaveRequest>
    fun findByEmployeeIdAndStatus(employeeId: String, status: LeaveStatus): List<JpaLeaveRequest>
    fun findByStatus(status: LeaveStatus): List<JpaLeaveRequest>

    @Query(
        """
        SELECT lr FROM JpaLeaveRequest lr
        JOIN JpaEmployee e ON lr.employeeId = e.employeeId
        WHERE e.storeId = :storeId
        """,
    )
    fun findByStoreId(@Param("storeId") storeId: String): List<JpaLeaveRequest>
}
