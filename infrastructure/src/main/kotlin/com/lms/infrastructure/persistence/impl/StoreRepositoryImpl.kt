package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.store.Store
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.store.StoreName
import com.lms.domain.model.store.StoreRepository
import com.lms.infrastructure.persistence.entity.JpaStore
import com.lms.infrastructure.persistence.repository.SpringDataStoreRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class StoreRepositoryImpl(private val springDataStoreRepository: SpringDataStoreRepository,) : StoreRepository {

    override fun findById(id: StoreId): Store? = springDataStoreRepository.findByIdOrNull(id.value)?.toDomain()

    override fun findByName(name: StoreName): Store? = springDataStoreRepository.findByName(name.value)?.toDomain()

    override fun findAll(): List<Store> = springDataStoreRepository.findAll().map { it.toDomain() }

    override fun save(store: Store): Store = springDataStoreRepository.save(JpaStore.fromDomain(store)).toDomain()

    override fun delete(store: Store) {
        springDataStoreRepository.deleteById(store.id.value)
    }
}
