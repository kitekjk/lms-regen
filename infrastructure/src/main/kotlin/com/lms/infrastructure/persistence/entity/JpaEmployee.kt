package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.employee.Employee
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeName
import com.lms.domain.model.employee.EmployeeType
import com.lms.domain.model.employee.RemainingLeave
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.UserId
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "employees")
class JpaEmployee(
    @Id
    @Column(name = "employee_id")
    val employeeId: String = "",

    @Column(name = "user_id", nullable = false)
    val userId: String = "",

    @Column(name = "name", nullable = false)
    val name: String = "",

    @Enumerated(EnumType.STRING)
    @Column(name = "employee_type", nullable = false)
    val employeeType: EmployeeType = EmployeeType.REGULAR,

    @Column(name = "store_id")
    val storeId: String? = null,

    @Column(name = "remaining_leave", nullable = false, precision = 5, scale = 1)
    val remainingLeave: BigDecimal = BigDecimal.ZERO,

    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,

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

    fun toDomain(): Employee = Employee.reconstruct(
        id = EmployeeId(employeeId),
        userId = UserId(userId),
        name = EmployeeName(name),
        employeeType = employeeType,
        storeId = storeId?.let { StoreId(it) },
        remainingLeave = RemainingLeave(remainingLeave),
        isActive = isActive,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(employee: Employee): JpaEmployee = JpaEmployee(
            employeeId = employee.id.value,
            userId = employee.userId.value,
            name = employee.name.value,
            employeeType = employee.employeeType,
            storeId = employee.storeId?.value,
            remainingLeave = employee.remainingLeave.value,
            isActive = employee.isActive,
            createdAt = employee.createdAt,
        )
    }
}
