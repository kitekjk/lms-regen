package com.lms.domain.model.auditlog

enum class ActionType(val description: String) {
    CREATE("생성"),
    UPDATE("수정"),
    DELETE("삭제")
}
