package com.lms.interfaces.web.controller

import com.lms.application.payroll.CalculatePayrollAppService
import com.lms.application.payroll.ExecutePayrollBatchAppService
import com.lms.application.payroll.GetPayrollAppService
import com.lms.application.payroll.GetPayrollBatchHistoryAppService
import com.lms.application.payroll.PayrollBatchResult
import com.lms.application.payroll.PayrollResult
import com.lms.infrastructure.security.JwtTokenProvider
import com.ninjasquad.springmockk.MockkBean
import io.kotest.core.spec.style.StringSpec
import io.kotest.extensions.spring.SpringExtension
import io.mockk.every
import org.junit.jupiter.api.Tag
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.math.BigDecimal
import java.time.Instant

@WebMvcTest(PayrollController::class)
@Tag("Integration")
class PayrollControllerTest : StringSpec() {

    override fun extensions() = listOf(SpringExtension)

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var jwtTokenProvider: JwtTokenProvider

    @MockkBean
    lateinit var calculatePayrollAppService: CalculatePayrollAppService

    @MockkBean
    lateinit var executePayrollBatchAppService: ExecutePayrollBatchAppService

    @MockkBean
    lateinit var getPayrollAppService: GetPayrollAppService

    @MockkBean
    lateinit var getPayrollBatchHistoryAppService: GetPayrollBatchHistoryAppService

    init {
        val now = Instant.parse("2026-03-10T09:00:00Z")

        "TC-PAY-004-01: 개인 급여 계산 성공" {
            every { calculatePayrollAppService.execute(any()) } returns PayrollResult(
                id = "payroll-001",
                employeeId = "emp-001",
                period = "2026-02",
                baseAmount = BigDecimal("2000000"),
                overtimeAmount = BigDecimal("300000"),
                totalAmount = BigDecimal("2300000"),
                isPaid = false,
                calculatedAt = now,
            )

            mockMvc.perform(
                post("/api/payrolls/calculate")
                    .with(csrf())
                    .with(user("admin-user").roles("SUPER_ADMIN"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "employeeId": "emp-001",
                            "period": "2026-02",
                            "hourlyRate": 15000
                        }
                        """.trimIndent(),
                    ),
            )
                .andExpect(status().isCreated)
                .andExpect(jsonPath("$.id").value("payroll-001"))
                .andExpect(jsonPath("$.employeeId").value("emp-001"))
                .andExpect(jsonPath("$.period").value("2026-02"))
                .andExpect(jsonPath("$.baseAmount").value(2000000))
                .andExpect(jsonPath("$.overtimeAmount").value(300000))
                .andExpect(jsonPath("$.totalAmount").value(2300000))
                .andExpect(jsonPath("$.isPaid").value(false))
        }

        "TC-PAY-005-01: 일괄 급여 계산 성공" {
            every { executePayrollBatchAppService.execute(any()) } returns PayrollBatchResult(
                batchId = "batch-001",
                period = "2026-02",
                totalCount = 10,
                successCount = 9,
                failureCount = 1,
                status = "FAILED",
            )

            mockMvc.perform(
                post("/api/payrolls/batch")
                    .with(csrf())
                    .with(user("admin-user").roles("SUPER_ADMIN"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "period": "2026-02",
                            "storeId": "store-001",
                            "hourlyRate": 15000
                        }
                        """.trimIndent(),
                    ),
            )
                .andExpect(status().isCreated)
                .andExpect(jsonPath("$.batchId").value("batch-001"))
                .andExpect(jsonPath("$.period").value("2026-02"))
                .andExpect(jsonPath("$.totalCount").value(10))
                .andExpect(jsonPath("$.successCount").value(9))
                .andExpect(jsonPath("$.failureCount").value(1))
                .andExpect(jsonPath("$.status").value("FAILED"))
        }

        "TC-PAY-006-01: 급여 목록 조회 성공" {
            every { getPayrollAppService.execute(any()) } returns listOf(
                PayrollResult(
                    id = "payroll-001",
                    employeeId = "emp-001",
                    period = "2026-02",
                    baseAmount = BigDecimal("2000000"),
                    overtimeAmount = BigDecimal("300000"),
                    totalAmount = BigDecimal("2300000"),
                    isPaid = false,
                    calculatedAt = now,
                ),
                PayrollResult(
                    id = "payroll-002",
                    employeeId = "emp-001",
                    period = "2026-01",
                    baseAmount = BigDecimal("1800000"),
                    overtimeAmount = BigDecimal("150000"),
                    totalAmount = BigDecimal("1950000"),
                    isPaid = true,
                    calculatedAt = now,
                ),
            )

            mockMvc.perform(
                get("/api/payrolls")
                    .param("employeeId", "emp-001")
                    .with(user("employee-user").roles("EMPLOYEE")),
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("payroll-001"))
                .andExpect(jsonPath("$[0].period").value("2026-02"))
                .andExpect(jsonPath("$[0].totalAmount").value(2300000))
                .andExpect(jsonPath("$[1].id").value("payroll-002"))
                .andExpect(jsonPath("$[1].period").value("2026-01"))
                .andExpect(jsonPath("$[1].isPaid").value(true))
        }
    }
}
