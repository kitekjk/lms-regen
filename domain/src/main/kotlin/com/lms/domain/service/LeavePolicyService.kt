package com.lms.domain.service

import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.LeaveException
import com.lms.domain.model.employee.Employee
import com.lms.domain.model.leave.LeavePeriod
import com.lms.domain.model.leave.LeaveRequest
import com.lms.domain.model.leave.LeaveStatus
import com.lms.domain.model.leave.LeaveType
import java.math.BigDecimal
import java.time.LocalDate

class LeavePolicyService {

    fun validate(
        employee: Employee,
        leavePeriod: LeavePeriod,
        leaveType: LeaveType,
        existingRequests: List<LeaveRequest>,
        today: LocalDate
    ) {
        validateNotPastDate(leavePeriod, today)
        validateNoOverlap(leavePeriod, existingRequests)
        if (leaveType == LeaveType.ANNUAL) {
            validateRemainingLeave(employee, leavePeriod)
        }
    }

    private fun validateNotPastDate(leavePeriod: LeavePeriod, today: LocalDate) {
        if (leavePeriod.startDate.isBefore(today)) {
            throw LeaveException(ErrorCode.LEAVE007)
        }
    }

    private fun validateNoOverlap(leavePeriod: LeavePeriod, existingRequests: List<LeaveRequest>) {
        val activeRequests = existingRequests.filter {
            it.status == LeaveStatus.PENDING || it.status == LeaveStatus.APPROVED
        }
        val hasOverlap = activeRequests.any { it.leavePeriod.overlapsWith(leavePeriod) }
        if (hasOverlap) {
            throw LeaveException(ErrorCode.LEAVE006)
        }
    }

    private fun validateRemainingLeave(employee: Employee, leavePeriod: LeavePeriod) {
        val requiredDays = BigDecimal.valueOf(leavePeriod.dayCount())
        if (employee.remainingLeave.value < requiredDays) {
            throw com.lms.domain.exception.EmployeeException(ErrorCode.EMP003)
        }
    }
}
