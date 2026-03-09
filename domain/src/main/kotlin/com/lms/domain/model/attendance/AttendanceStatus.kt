package com.lms.domain.model.attendance

enum class AttendanceStatus(val description: String) {
    NORMAL("정상"),
    LATE("지각"),
    EARLY_LEAVE("조퇴"),
    ABSENT("결근"),
    PENDING("대기")
}
