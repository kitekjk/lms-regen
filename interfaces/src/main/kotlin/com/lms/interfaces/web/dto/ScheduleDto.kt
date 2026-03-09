package com.lms.interfaces.web.dto

import com.lms.application.schedule.WorkScheduleResult
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

data class CreateWorkScheduleRequest(
    @field:NotBlank(message = "근로자 ID는 필수입니다")
    val employeeId: String,
    @field:NotBlank(message = "매장 ID는 필수입니다")
    val storeId: String,
    @field:NotNull(message = "근무일은 필수입니다")
    val workDate: LocalDate,
    @field:NotNull(message = "시작 시간은 필수입니다")
    val startTime: LocalTime,
    @field:NotNull(message = "종료 시간은 필수입니다")
    val endTime: LocalTime
)

data class UpdateWorkScheduleRequest(val workDate: LocalDate?, val startTime: LocalTime?, val endTime: LocalTime?)

data class WorkScheduleResponse(
    val id: String,
    val employeeId: String,
    val storeId: String,
    val workDate: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val isConfirmed: Boolean,
    val createdAt: Instant
) {
    companion object {
        fun from(result: WorkScheduleResult) = WorkScheduleResponse(
            id = result.id,
            employeeId = result.employeeId,
            storeId = result.storeId,
            workDate = result.workDate,
            startTime = result.startTime,
            endTime = result.endTime,
            isConfirmed = result.isConfirmed,
            createdAt = result.createdAt
        )
    }
}
