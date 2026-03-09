package com.lms.interfaces.web.controller

import com.lms.application.leave.*
import com.lms.domain.common.DomainContext
import com.lms.infrastructure.security.SecurityUtils
import com.lms.interfaces.web.dto.*
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.time.Instant

@RestController
@RequestMapping("/api/leave-requests")
class LeaveRequestController(
    private val createLeaveRequestAppService: CreateLeaveRequestAppService,
    private val approveLeaveRequestAppService: ApproveLeaveRequestAppService,
    private val rejectLeaveRequestAppService: RejectLeaveRequestAppService,
    private val cancelLeaveRequestAppService: CancelLeaveRequestAppService,
    private val getLeaveRequestAppService: GetLeaveRequestAppService
) {
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER', 'EMPLOYEE')")
    fun create(@Valid @RequestBody request: CreateLeaveRequestRequest): ResponseEntity<LeaveRequestResponse> {
        val result = createLeaveRequestAppService.execute(
            CreateLeaveRequestCommand(
                request.employeeId,
                request.leaveType,
                request.startDate,
                request.endDate,
                request.reason
            )
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(LeaveRequestResponse.from(result))
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun approve(@PathVariable id: String): ResponseEntity<LeaveRequestResponse> {
        val context = DomainContext(
            userId = SecurityUtils.getCurrentUserId(),
            userName = "",
            requestedAt = Instant.now()
        )
        val result = approveLeaveRequestAppService.execute(ApproveLeaveRequestCommand(id), context)
        return ResponseEntity.ok(LeaveRequestResponse.from(result))
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun reject(
        @PathVariable id: String,
        @Valid @RequestBody request: RejectLeaveRequestRequest
    ): ResponseEntity<LeaveRequestResponse> {
        val context = DomainContext(
            userId = SecurityUtils.getCurrentUserId(),
            userName = "",
            requestedAt = Instant.now()
        )
        val result = rejectLeaveRequestAppService.execute(
            RejectLeaveRequestCommand(id, request.rejectionReason),
            context
        )
        return ResponseEntity.ok(LeaveRequestResponse.from(result))
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER', 'EMPLOYEE')")
    fun cancel(@PathVariable id: String): ResponseEntity<LeaveRequestResponse> {
        val context = DomainContext(
            userId = SecurityUtils.getCurrentUserId(),
            userName = "",
            requestedAt = Instant.now()
        )
        val result = cancelLeaveRequestAppService.execute(CancelLeaveRequestCommand(id), context)
        return ResponseEntity.ok(LeaveRequestResponse.from(result))
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER', 'EMPLOYEE')")
    fun list(
        @RequestParam(required = false) employeeId: String?,
        @RequestParam(required = false) storeId: String?,
        @RequestParam(required = false) status: String?
    ): ResponseEntity<List<LeaveRequestResponse>> {
        val result = getLeaveRequestAppService.execute(
            GetLeaveRequestCommand(employeeId, storeId, status)
        )
        return ResponseEntity.ok(result.map { LeaveRequestResponse.from(it) })
    }
}
