package com.lms.application.employee

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.EmployeeException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.user.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class DeactivateEmployeeCommand(val employeeId: String)

@Service
@Transactional
class DeactivateEmployeeAppService(
    private val employeeRepository: EmployeeRepository,
    private val userRepository: UserRepository
) {
    fun execute(command: DeactivateEmployeeCommand, context: DomainContext): EmployeeResult {
        val employee = employeeRepository.findById(EmployeeId(command.employeeId))
            ?: throw EmployeeException(ErrorCode.EMP001)

        val deactivatedEmployee = employee.deactivate(context)
        employeeRepository.save(deactivatedEmployee)

        val user = userRepository.findById(employee.userId)
        if (user != null) {
            userRepository.save(user.deactivate(context))
        }

        return EmployeeResult.from(deactivatedEmployee)
    }
}
