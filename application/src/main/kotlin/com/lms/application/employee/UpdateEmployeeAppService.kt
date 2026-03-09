package com.lms.application.employee

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.EmployeeException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.employee.*
import com.lms.domain.model.store.StoreId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class UpdateEmployeeCommand(
    val employeeId: String,
    val name: String?,
    val employeeType: String?,
    val storeId: String?
)

@Service
@Transactional
class UpdateEmployeeAppService(private val employeeRepository: EmployeeRepository) {
    fun execute(command: UpdateEmployeeCommand, context: DomainContext): EmployeeResult {
        var employee = employeeRepository.findById(EmployeeId(command.employeeId))
            ?: throw EmployeeException(ErrorCode.EMP001)

        if (command.name != null) {
            employee = employee.changeName(context, EmployeeName(command.name))
        }
        if (command.employeeType != null) {
            employee = employee.changeType(context, EmployeeType.valueOf(command.employeeType))
        }
        if (command.storeId != null) {
            employee = employee.assignStore(context, StoreId(command.storeId))
        }

        return EmployeeResult.from(employeeRepository.save(employee))
    }
}
