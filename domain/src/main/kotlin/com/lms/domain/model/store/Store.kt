package com.lms.domain.model.store

import com.lms.domain.common.DomainContext
import java.time.Instant

data class Store private constructor(
    val id: StoreId,
    val name: StoreName,
    val location: StoreLocation,
    val createdAt: Instant
) {
    companion object {
        fun create(name: StoreName, location: StoreLocation, createdAt: Instant): Store = Store(
            id = StoreId.generate(),
            name = name,
            location = location,
            createdAt = createdAt
        )

        fun reconstruct(id: StoreId, name: StoreName, location: StoreLocation, createdAt: Instant): Store = Store(
            id = id,
            name = name,
            location = location,
            createdAt = createdAt
        )
    }

    fun updateName(context: DomainContext, name: StoreName): Store = copy(name = name)

    fun updateLocation(context: DomainContext, location: StoreLocation): Store = copy(location = location)
}
