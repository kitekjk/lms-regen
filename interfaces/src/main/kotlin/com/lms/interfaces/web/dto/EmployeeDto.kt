package com.lms.interfaces.web.dto

import com.lms.application.employee.EmployeeResult
import jakarta.validation.constraints.NotBlank
import java.math.BigDecimal
import java.time.Instant

data class CreateEmployeeRequest(
    @field:NotBlank(message = "사용자 ID는 필수입니다")
    val userId: String,
    @field:NotBlank(message = "이름은 필수입니다")
    val name: String,
    @field:NotBlank(message = "근로자 유형은 필수입니다")
    val employeeType: String,
    val storeId: String?
)

data class UpdateEmployeeRequest(val name: String?, val employeeType: String?, val storeId: String?)

data class EmployeeResponse(
    val id: String,
    val userId: String,
    val name: String,
    val employeeType: String,
    val storeId: String?,
    val remainingLeave: BigDecimal,
    val isActive: Boolean,
    val createdAt: Instant
) {
    companion object {
        fun from(result: EmployeeResult) = EmployeeResponse(
            id = result.id,
            userId = result.userId,
            name = result.name,
            employeeType = result.employeeType,
            storeId = result.storeId,
            remainingLeave = result.remainingLeave,
            isActive = result.isActive,
            createdAt = result.createdAt
        )
    }
}
