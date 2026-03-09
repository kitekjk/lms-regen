package com.lms.interfaces.web.controller

import com.lms.application.attendance.*
import com.lms.domain.common.DomainContext
import com.lms.infrastructure.security.SecurityUtils
import com.lms.interfaces.web.dto.*
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.time.Instant
import java.time.LocalDate

@RestController
@RequestMapping("/api/attendance")
class AttendanceController(
    private val checkInAppService: CheckInAppService,
    private val checkOutAppService: CheckOutAppService,
    private val adjustAttendanceAppService: AdjustAttendanceAppService,
    private val getAttendanceAppService: GetAttendanceAppService
) {
    @PostMapping("/check-in")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER', 'EMPLOYEE')")
    fun checkIn(@Valid @RequestBody request: CheckInRequest): ResponseEntity<AttendanceRecordResponse> {
        val result = checkInAppService.execute(CheckInCommand(request.employeeId))
        return ResponseEntity.status(HttpStatus.CREATED).body(AttendanceRecordResponse.from(result))
    }

    @PostMapping("/check-out")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER', 'EMPLOYEE')")
    fun checkOut(@Valid @RequestBody request: CheckOutRequest): ResponseEntity<AttendanceRecordResponse> {
        val result = checkOutAppService.execute(CheckOutCommand(request.employeeId))
        return ResponseEntity.ok(AttendanceRecordResponse.from(result))
    }

    @PutMapping("/{id}/adjust")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun adjust(
        @PathVariable id: String,
        @Valid @RequestBody request: AdjustAttendanceRequest
    ): ResponseEntity<AttendanceRecordResponse> {
        val context = DomainContext(
            userId = SecurityUtils.getCurrentUserId(),
            userName = "",
            requestedAt = Instant.now()
        )
        val result = adjustAttendanceAppService.execute(
            AdjustAttendanceCommand(id, request.checkInTime, request.checkOutTime, request.reason),
            context
        )
        return ResponseEntity.ok(AttendanceRecordResponse.from(result))
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER', 'EMPLOYEE')")
    fun list(
        @RequestParam(required = false) employeeId: String?,
        @RequestParam(required = false) storeId: String?,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate
    ): ResponseEntity<List<AttendanceRecordResponse>> {
        val result = getAttendanceAppService.execute(
            GetAttendanceCommand(employeeId, storeId, startDate, endDate)
        )
        return ResponseEntity.ok(result.map { AttendanceRecordResponse.from(it) })
    }
}
