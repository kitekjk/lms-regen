package com.lms.domain.model.leave

enum class LeaveStatus(val description: String) {
    PENDING("대기"),
    APPROVED("승인"),
    REJECTED("거부"),
    CANCELLED("취소")
}
