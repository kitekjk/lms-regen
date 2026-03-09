package com.lms.domain.model.leave

enum class LeaveType(val description: String, val requiresApproval: Boolean = true) {
    ANNUAL("연차"),
    SICK("병가"),
    PERSONAL("개인 사유"),
    MATERNITY("출산 휴가"),
    PATERNITY("배우자 출산 휴가"),
    BEREAVEMENT("경조 휴가"),
    UNPAID("무급 휴가")
}
