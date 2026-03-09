package com.lms.domain.model.employee

import com.lms.domain.common.DomainContext
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.UserId
import java.math.BigDecimal
import java.time.Instant

data class Employee private constructor(
    val id: EmployeeId,
    val userId: UserId,
    val name: EmployeeName,
    val employeeType: EmployeeType,
    val storeId: StoreId?,
    val remainingLeave: RemainingLeave,
    val isActive: Boolean,
    val createdAt: Instant
) {
    companion object {
        fun create(
            userId: UserId,
            name: EmployeeName,
            employeeType: EmployeeType,
            storeId: StoreId?,
            createdAt: Instant
        ): Employee = Employee(
            id = EmployeeId.generate(),
            userId = userId,
            name = name,
            employeeType = employeeType,
            storeId = storeId,
            remainingLeave = RemainingLeave(employeeType.initialLeave),
            isActive = true,
            createdAt = createdAt
        )

        fun reconstruct(
            id: EmployeeId,
            userId: UserId,
            name: EmployeeName,
            employeeType: EmployeeType,
            storeId: StoreId?,
            remainingLeave: RemainingLeave,
            isActive: Boolean,
            createdAt: Instant
        ): Employee = Employee(
            id = id,
            userId = userId,
            name = name,
            employeeType = employeeType,
            storeId = storeId,
            remainingLeave = remainingLeave,
            isActive = isActive,
            createdAt = createdAt
        )
    }

    fun changeName(context: DomainContext, name: EmployeeName): Employee = copy(name = name)

    fun changeType(context: DomainContext, type: EmployeeType): Employee = copy(employeeType = type)

    fun assignStore(context: DomainContext, storeId: StoreId): Employee = copy(storeId = storeId)

    fun deactivate(context: DomainContext): Employee = copy(isActive = false)

    fun deductLeave(context: DomainContext, days: BigDecimal): Employee =
        copy(remainingLeave = remainingLeave.deduct(days))

    fun restoreLeave(context: DomainContext, days: BigDecimal): Employee =
        copy(remainingLeave = remainingLeave.restore(days))
}
