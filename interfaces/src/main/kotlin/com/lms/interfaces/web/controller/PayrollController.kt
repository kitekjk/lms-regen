package com.lms.interfaces.web.controller

import com.lms.application.payroll.*
import com.lms.interfaces.web.dto.*
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/payrolls")
class PayrollController(
    private val calculatePayrollAppService: CalculatePayrollAppService,
    private val executePayrollBatchAppService: ExecutePayrollBatchAppService,
    private val getPayrollAppService: GetPayrollAppService,
    private val getPayrollBatchHistoryAppService: GetPayrollBatchHistoryAppService
) {
    @PostMapping("/calculate")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    fun calculate(@Valid @RequestBody request: CalculatePayrollRequest): ResponseEntity<PayrollResponse> {
        val result = calculatePayrollAppService.execute(
            CalculatePayrollCommand(request.employeeId, request.period, request.hourlyRate)
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(PayrollResponse.from(result))
    }

    @PostMapping("/batch")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    fun executeBatch(@Valid @RequestBody request: ExecutePayrollBatchRequest): ResponseEntity<PayrollBatchResponse> {
        val result = executePayrollBatchAppService.execute(
            ExecutePayrollBatchCommand(request.period, request.storeId, request.hourlyRate)
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(PayrollBatchResponse.from(result))
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER', 'EMPLOYEE')")
    fun list(
        @RequestParam(required = false) employeeId: String?,
        @RequestParam(required = false) period: String?
    ): ResponseEntity<List<PayrollResponse>> {
        val result = getPayrollAppService.execute(GetPayrollCommand(employeeId, period))
        return ResponseEntity.ok(result.map { PayrollResponse.from(it) })
    }

    @GetMapping("/batch-history")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    fun getBatchHistory(
        @RequestParam startDate: LocalDate,
        @RequestParam endDate: LocalDate
    ): ResponseEntity<List<PayrollBatchHistoryResponse>> {
        val result = getPayrollBatchHistoryAppService.execute(
            GetPayrollBatchHistoryCommand(startDate, endDate)
        )
        return ResponseEntity.ok(result.map { PayrollBatchHistoryResponse.from(it) })
    }
}
