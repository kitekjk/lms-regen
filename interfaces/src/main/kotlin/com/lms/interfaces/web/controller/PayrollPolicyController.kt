package com.lms.interfaces.web.controller

import com.lms.application.payroll.*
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
@RequestMapping("/api/payroll-policies")
@PreAuthorize("hasRole('SUPER_ADMIN')")
class PayrollPolicyController(
    private val createPayrollPolicyAppService: CreatePayrollPolicyAppService,
    private val getPayrollPolicyAppService: GetPayrollPolicyAppService,
    private val updatePayrollPolicyAppService: UpdatePayrollPolicyAppService,
    private val deletePayrollPolicyAppService: DeletePayrollPolicyAppService
) {
    @PostMapping
    fun create(@Valid @RequestBody request: CreatePayrollPolicyRequest): ResponseEntity<PayrollPolicyResponse> {
        val result = createPayrollPolicyAppService.execute(
            CreatePayrollPolicyCommand(
                request.policyType,
                request.multiplier,
                request.effectiveFrom,
                request.effectiveTo,
                request.description
            )
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(PayrollPolicyResponse.from(result))
    }

    @GetMapping
    fun list(): ResponseEntity<List<PayrollPolicyResponse>> {
        val result = getPayrollPolicyAppService.execute(GetPayrollPolicyCommand(policyId = null))
        return ResponseEntity.ok(result.map { PayrollPolicyResponse.from(it) })
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: String): ResponseEntity<PayrollPolicyResponse> {
        val result = getPayrollPolicyAppService.execute(GetPayrollPolicyCommand(policyId = id))
        return ResponseEntity.ok(PayrollPolicyResponse.from(result.first()))
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: String,
        @Valid @RequestBody request: UpdatePayrollPolicyRequest
    ): ResponseEntity<PayrollPolicyResponse> {
        val context = DomainContext(
            userId = SecurityUtils.getCurrentUserId(),
            userName = "",
            requestedAt = Instant.now()
        )
        val result = updatePayrollPolicyAppService.execute(
            UpdatePayrollPolicyCommand(id, request.multiplier, request.effectiveTo),
            context
        )
        return ResponseEntity.ok(PayrollPolicyResponse.from(result))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: String): ResponseEntity<Void> {
        deletePayrollPolicyAppService.execute(DeletePayrollPolicyCommand(id))
        return ResponseEntity.noContent().build()
    }
}
