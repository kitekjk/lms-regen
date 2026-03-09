package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.payroll.Payroll
import com.lms.domain.model.payroll.PayrollId
import com.lms.domain.model.payroll.PayrollPeriod
import com.lms.domain.model.payroll.PayrollRepository
import com.lms.infrastructure.persistence.entity.JpaPayroll
import com.lms.infrastructure.persistence.repository.SpringDataPayrollRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class PayrollRepositoryImpl(private val springDataPayrollRepository: SpringDataPayrollRepository,) : PayrollRepository {

    override fun findById(id: PayrollId): Payroll? = springDataPayrollRepository.findByIdOrNull(id.value)?.toDomain()

    override fun findByEmployeeIdAndPeriod(employeeId: EmployeeId, period: PayrollPeriod): Payroll? =
        springDataPayrollRepository
            .findByEmployeeIdAndPeriod(employeeId.value, period.value)
            ?.toDomain()

    override fun findByEmployeeId(employeeId: EmployeeId): List<Payroll> =
        springDataPayrollRepository.findByEmployeeId(employeeId.value).map { it.toDomain() }

    override fun findByPeriod(period: PayrollPeriod): List<Payroll> =
        springDataPayrollRepository.findByPeriod(period.value).map { it.toDomain() }

    override fun save(payroll: Payroll): Payroll =
        springDataPayrollRepository.save(JpaPayroll.fromDomain(payroll)).toDomain()
}
