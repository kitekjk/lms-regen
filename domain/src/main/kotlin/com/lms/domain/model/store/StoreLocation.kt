package com.lms.domain.model.store

data class StoreLocation(val value: String) {
    init {
        require(value.isNotBlank()) { "매장 위치는 비어있을 수 없습니다" }
    }
}
