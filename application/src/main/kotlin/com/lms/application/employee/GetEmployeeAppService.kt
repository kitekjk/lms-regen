package com.lms.application.employee

import com.lms.domain.exception.EmployeeException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.store.StoreId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class GetEmployeeCommand(val employeeId: String?, val storeId: String?)

@Service
@Transactional(readOnly = true)
class GetEmployeeAppService(private val employeeRepository: EmployeeRepository) {
    fun execute(command: GetEmployeeCommand): List<EmployeeResult> = when {
        command.employeeId != null -> {
            val employee = employeeRepository.findById(EmployeeId(command.employeeId))
                ?: throw EmployeeException(ErrorCode.EMP001)
            listOf(EmployeeResult.from(employee))
        }
        command.storeId != null -> {
            employeeRepository.findByStoreId(StoreId(command.storeId))
                .map { EmployeeResult.from(it) }
        }
        else -> throw IllegalArgumentException("employeeId 또는 storeId가 필요합니다")
    }
}
