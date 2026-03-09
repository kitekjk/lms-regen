package com.lms.domain.model.employee

import com.lms.domain.exception.EmployeeException
import com.lms.domain.exception.ErrorCode
import java.math.BigDecimal

data class RemainingLeave(val value: BigDecimal) {
    init {
        require(value >= BigDecimal.ZERO) { "잔여 연차는 0 이상이어야 합니다" }
    }

    fun deduct(days: BigDecimal): RemainingLeave {
        if (value < days) {
            throw EmployeeException(ErrorCode.EMP003)
        }
        return RemainingLeave(value.subtract(days))
    }

    fun restore(days: BigDecimal): RemainingLeave = RemainingLeave(value.add(days))
}
