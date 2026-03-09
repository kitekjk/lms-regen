package com.lms.infrastructure.persistence.repository

import com.lms.infrastructure.persistence.entity.JpaStore
import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataStoreRepository : JpaRepository<JpaStore, String> {
    fun findByName(name: String): JpaStore?
}
