package com.lms.interfaces.web.controller

import com.lms.application.employee.*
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
@RequestMapping("/api/employees")
class EmployeeController(
    private val createEmployeeAppService: CreateEmployeeAppService,
    private val getEmployeeAppService: GetEmployeeAppService,
    private val updateEmployeeAppService: UpdateEmployeeAppService,
    private val deactivateEmployeeAppService: DeactivateEmployeeAppService
) {
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun create(@Valid @RequestBody request: CreateEmployeeRequest): ResponseEntity<EmployeeResponse> {
        val result = createEmployeeAppService.execute(
            CreateEmployeeCommand(request.userId, request.name, request.employeeType, request.storeId)
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(EmployeeResponse.from(result))
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun list(@RequestParam(required = false) storeId: String?): ResponseEntity<List<EmployeeResponse>> {
        val result = getEmployeeAppService.execute(GetEmployeeCommand(employeeId = null, storeId = storeId))
        return ResponseEntity.ok(result.map { EmployeeResponse.from(it) })
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER', 'EMPLOYEE')")
    fun getById(@PathVariable id: String): ResponseEntity<EmployeeResponse> {
        val result = getEmployeeAppService.execute(GetEmployeeCommand(employeeId = id, storeId = null))
        return ResponseEntity.ok(EmployeeResponse.from(result.first()))
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun update(
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateEmployeeRequest
    ): ResponseEntity<EmployeeResponse> {
        val context = DomainContext(
            userId = SecurityUtils.getCurrentUserId(),
            userName = "",
            requestedAt = Instant.now()
        )
        val result = updateEmployeeAppService.execute(
            UpdateEmployeeCommand(id, request.name, request.employeeType, request.storeId),
            context
        )
        return ResponseEntity.ok(EmployeeResponse.from(result))
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    fun deactivate(@PathVariable id: String): ResponseEntity<EmployeeResponse> {
        val context = DomainContext(
            userId = SecurityUtils.getCurrentUserId(),
            userName = "",
            requestedAt = Instant.now()
        )
        val result = deactivateEmployeeAppService.execute(DeactivateEmployeeCommand(id), context)
        return ResponseEntity.ok(EmployeeResponse.from(result))
    }
}
