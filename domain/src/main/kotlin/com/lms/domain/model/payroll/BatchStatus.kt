package com.lms.domain.model.payroll

enum class BatchStatus(val description: String) {
    RUNNING("실행 중"),
    COMPLETED("완료"),
    FAILED("실패")
}
