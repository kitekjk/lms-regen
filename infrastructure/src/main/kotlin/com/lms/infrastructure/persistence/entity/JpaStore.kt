package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.store.Store
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.store.StoreLocation
import com.lms.domain.model.store.StoreName
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "stores")
class JpaStore(
    @Id
    @Column(name = "store_id")
    val storeId: String = "",

    @Column(name = "name", nullable = false)
    val name: String = "",

    @Column(name = "location", nullable = false)
    val location: String = "",

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
) {
    @PrePersist
    fun onPrePersist() {
        updatedAt = Instant.now()
    }

    @PreUpdate
    fun onPreUpdate() {
        updatedAt = Instant.now()
    }

    fun toDomain(): Store = Store.reconstruct(
        id = StoreId(storeId),
        name = StoreName(name),
        location = StoreLocation(location),
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(store: Store): JpaStore = JpaStore(
            storeId = store.id.value,
            name = store.name.value,
            location = store.location.value,
            createdAt = store.createdAt,
        )
    }
}
