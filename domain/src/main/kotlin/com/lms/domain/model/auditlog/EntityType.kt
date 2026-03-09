package com.lms.domain.model.auditlog

enum class EntityType(val description: String) {
    USER("사용자"),
    EMPLOYEE("근로자"),
    STORE("매장"),
    ATTENDANCE_RECORD("출퇴근 기록"),
    WORK_SCHEDULE("근무 일정"),
    LEAVE_REQUEST("휴가 신청"),
    PAYROLL("급여"),
    PAYROLL_POLICY("급여 정책")
}
