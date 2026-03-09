package com.lms.domain.model.employee

data class EmployeeName(val value: String) {
    init {
        require(value.isNotBlank()) { "근로자 이름은 비어있을 수 없습니다" }
    }
}
