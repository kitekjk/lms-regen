package com.lms.application.employee

import com.lms.domain.exception.EmployeeException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.StoreException
import com.lms.domain.model.employee.*
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.store.StoreRepository
import com.lms.domain.model.user.UserId
import com.lms.domain.model.user.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant

data class CreateEmployeeCommand(val userId: String, val name: String, val employeeType: String, val storeId: String?)

data class EmployeeResult(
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
        fun from(employee: Employee): EmployeeResult = EmployeeResult(
            id = employee.id.value,
            userId = employee.userId.value,
            name = employee.name.value,
            employeeType = employee.employeeType.name,
            storeId = employee.storeId?.value,
            remainingLeave = employee.remainingLeave.value,
            isActive = employee.isActive,
            createdAt = employee.createdAt
        )
    }
}

@Service
@Transactional
class CreateEmployeeAppService(
    private val employeeRepository: EmployeeRepository,
    private val userRepository: UserRepository,
    private val storeRepository: StoreRepository
) {
    fun execute(command: CreateEmployeeCommand): EmployeeResult {
        val userId = UserId(command.userId)
        userRepository.findById(userId)
            ?: throw EmployeeException(ErrorCode.EMP001, "사용자를 찾을 수 없습니다")

        if (employeeRepository.existsByUserId(userId)) {
            throw EmployeeException(ErrorCode.EMP002)
        }

        if (command.storeId != null) {
            storeRepository.findById(StoreId(command.storeId))
                ?: throw StoreException(ErrorCode.STORE001)
        }

        val employee = Employee.create(
            userId = userId,
            name = EmployeeName(command.name),
            employeeType = EmployeeType.valueOf(command.employeeType),
            storeId = command.storeId?.let { StoreId(it) },
            createdAt = Instant.now()
        )

        return EmployeeResult.from(employeeRepository.save(employee))
    }
}
