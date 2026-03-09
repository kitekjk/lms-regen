package com.lms.domain.model.store

import java.util.UUID

@JvmInline
value class StoreId(val value: String) {
    companion object {
        fun generate(): StoreId = StoreId(UUID.randomUUID().toString())
    }
}
