package com.lms.domain.model.user

enum class Role(val description: String) {
    SUPER_ADMIN("슈퍼 관리자"),
    MANAGER("매니저"),
    EMPLOYEE("근로자")
}
