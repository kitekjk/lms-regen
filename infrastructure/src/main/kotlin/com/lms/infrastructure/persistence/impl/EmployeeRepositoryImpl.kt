package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.employee.Employee
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.UserId
import com.lms.infrastructure.persistence.entity.JpaEmployee
import com.lms.infrastructure.persistence.repository.SpringDataEmployeeRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class EmployeeRepositoryImpl(private val springDataEmployeeRepository: SpringDataEmployeeRepository,) :
    EmployeeRepository {

    override fun findById(id: EmployeeId): Employee? = springDataEmployeeRepository.findByIdOrNull(id.value)?.toDomain()

    override fun findByUserId(userId: UserId): Employee? =
        springDataEmployeeRepository.findByUserId(userId.value)?.toDomain()

    override fun existsByUserId(userId: UserId): Boolean = springDataEmployeeRepository.existsByUserId(userId.value)

    override fun findByStoreId(storeId: StoreId): List<Employee> =
        springDataEmployeeRepository.findByStoreId(storeId.value).map { it.toDomain() }

    override fun save(employee: Employee): Employee =
        springDataEmployeeRepository.save(JpaEmployee.fromDomain(employee)).toDomain()
}
