package com.lms.domain.model.store

data class StoreName(val value: String) {
    init {
        require(value.isNotBlank()) { "매장명은 비어있을 수 없습니다" }
    }
}
