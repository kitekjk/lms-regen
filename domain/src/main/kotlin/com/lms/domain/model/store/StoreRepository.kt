package com.lms.domain.model.store

interface StoreRepository {
    fun findById(id: StoreId): Store?
    fun findByName(name: StoreName): Store?
    fun findAll(): List<Store>
    fun save(store: Store): Store
    fun delete(store: Store)
}
