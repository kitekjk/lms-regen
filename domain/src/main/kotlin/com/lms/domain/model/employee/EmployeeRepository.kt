package com.lms.domain.model.employee

import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.UserId

interface EmployeeRepository {
    fun findById(id: EmployeeId): Employee?
    fun findByUserId(userId: UserId): Employee?
    fun existsByUserId(userId: UserId): Boolean
    fun findByStoreId(storeId: StoreId): List<Employee>
    fun save(employee: Employee): Employee
}
