package com.lms.interfaces.web.controller

import com.lms.application.schedule.*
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
@RequestMapping("/api/schedules")
class WorkScheduleController(
    private val createWorkScheduleAppService: CreateWorkScheduleAppService,
    private val getWorkScheduleAppService: GetWorkScheduleAppService,
    private val updateWorkScheduleAppService: UpdateWorkScheduleAppService,
    private val deleteWorkScheduleAppService: DeleteWorkScheduleAppService
) {
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun create(@Valid @RequestBody request: CreateWorkScheduleRequest): ResponseEntity<WorkScheduleResponse> {
        val result = createWorkScheduleAppService.execute(
            CreateWorkScheduleCommand(
                request.employeeId,
                request.storeId,
                request.workDate,
                request.startTime,
                request.endTime
            )
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(WorkScheduleResponse.from(result))
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER', 'EMPLOYEE')")
    fun list(
        @RequestParam(required = false) employeeId: String?,
        @RequestParam(required = false) storeId: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate?
    ): ResponseEntity<List<WorkScheduleResponse>> {
        val result = getWorkScheduleAppService.execute(
            GetWorkScheduleCommand(employeeId, storeId, startDate, endDate)
        )
        return ResponseEntity.ok(result.map { WorkScheduleResponse.from(it) })
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun update(
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateWorkScheduleRequest
    ): ResponseEntity<WorkScheduleResponse> {
        val context = DomainContext(
            userId = SecurityUtils.getCurrentUserId(),
            userName = "",
            requestedAt = Instant.now()
        )
        val result = updateWorkScheduleAppService.execute(
            UpdateWorkScheduleCommand(id, request.workDate, request.startTime, request.endTime),
            context
        )
        return ResponseEntity.ok(WorkScheduleResponse.from(result))
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun delete(@PathVariable id: String): ResponseEntity<Void> {
        deleteWorkScheduleAppService.execute(DeleteWorkScheduleCommand(id))
        return ResponseEntity.noContent().build()
    }
}
