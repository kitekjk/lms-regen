package com.lms.interfaces.web.controller

import com.lms.application.employee.CreateEmployeeAppService
import com.lms.application.employee.DeactivateEmployeeAppService
import com.lms.application.employee.EmployeeResult
import com.lms.application.employee.GetEmployeeAppService
import com.lms.application.employee.UpdateEmployeeAppService
import com.lms.infrastructure.security.JwtTokenProvider
import com.lms.infrastructure.security.SecurityUtils
import com.ninjasquad.springmockk.MockkBean
import io.kotest.core.spec.style.StringSpec
import io.kotest.extensions.spring.SpringExtension
import io.mockk.every
import io.mockk.mockkObject
import org.junit.jupiter.api.Tag
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.math.BigDecimal
import java.time.Instant

@WebMvcTest(EmployeeController::class)
@Tag("Integration")
class EmployeeControllerTest : StringSpec() {

    override fun extensions() = listOf(SpringExtension)

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var jwtTokenProvider: JwtTokenProvider

    @MockkBean
    lateinit var createEmployeeAppService: CreateEmployeeAppService

    @MockkBean
    lateinit var getEmployeeAppService: GetEmployeeAppService

    @MockkBean
    lateinit var updateEmployeeAppService: UpdateEmployeeAppService

    @MockkBean
    lateinit var deactivateEmployeeAppService: DeactivateEmployeeAppService

    init {
        val now = Instant.parse("2026-01-15T09:00:00Z")

        "TC-EMP-001-06: 근로자 생성 성공" {
            every { createEmployeeAppService.execute(any()) } returns EmployeeResult(
                id = "emp-001",
                userId = "user-001",
                name = "김직원",
                employeeType = "FULL_TIME",
                storeId = "store-001",
                remainingLeave = BigDecimal("15.0"),
                isActive = true,
                createdAt = now,
            )

            mockMvc.perform(
                post("/api/employees")
                    .with(csrf())
                    .with(user("admin-user").roles("SUPER_ADMIN"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "userId": "user-001",
                            "name": "김직원",
                            "employeeType": "FULL_TIME",
                            "storeId": "store-001"
                        }
                        """.trimIndent(),
                    ),
            )
                .andExpect(status().isCreated)
                .andExpect(jsonPath("$.id").value("emp-001"))
                .andExpect(jsonPath("$.userId").value("user-001"))
                .andExpect(jsonPath("$.name").value("김직원"))
                .andExpect(jsonPath("$.employeeType").value("FULL_TIME"))
                .andExpect(jsonPath("$.storeId").value("store-001"))
                .andExpect(jsonPath("$.remainingLeave").value(15.0))
                .andExpect(jsonPath("$.isActive").value(true))
        }

        "TC-EMP-002-06: 매장별 근로자 목록 조회 성공" {
            every { getEmployeeAppService.execute(any()) } returns listOf(
                EmployeeResult(
                    id = "emp-001",
                    userId = "user-001",
                    name = "김직원",
                    employeeType = "FULL_TIME",
                    storeId = "store-001",
                    remainingLeave = BigDecimal("15.0"),
                    isActive = true,
                    createdAt = now,
                ),
                EmployeeResult(
                    id = "emp-002",
                    userId = "user-002",
                    name = "이알바",
                    employeeType = "PART_TIME",
                    storeId = "store-001",
                    remainingLeave = BigDecimal("0.0"),
                    isActive = true,
                    createdAt = now,
                ),
            )

            mockMvc.perform(
                get("/api/employees")
                    .param("storeId", "store-001")
                    .with(user("manager-user").roles("MANAGER")),
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("emp-001"))
                .andExpect(jsonPath("$[0].name").value("김직원"))
                .andExpect(jsonPath("$[1].id").value("emp-002"))
                .andExpect(jsonPath("$[1].name").value("이알바"))
        }

        "TC-EMP-003-04: 근로자 상세 조회 성공" {
            every { getEmployeeAppService.execute(any()) } returns listOf(
                EmployeeResult(
                    id = "emp-001",
                    userId = "user-001",
                    name = "김직원",
                    employeeType = "FULL_TIME",
                    storeId = "store-001",
                    remainingLeave = BigDecimal("15.0"),
                    isActive = true,
                    createdAt = now,
                ),
            )

            mockMvc.perform(
                get("/api/employees/emp-001")
                    .with(user("employee-user").roles("EMPLOYEE")),
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.id").value("emp-001"))
                .andExpect(jsonPath("$.name").value("김직원"))
                .andExpect(jsonPath("$.employeeType").value("FULL_TIME"))
        }

        "TC-EMP-004-06: 근로자 비활성화 성공" {
            mockkObject(SecurityUtils)
            every { SecurityUtils.getCurrentUserId() } returns "admin-user"
            every { deactivateEmployeeAppService.execute(any(), any()) } returns EmployeeResult(
                id = "emp-001",
                userId = "user-001",
                name = "김직원",
                employeeType = "FULL_TIME",
                storeId = "store-001",
                remainingLeave = BigDecimal("15.0"),
                isActive = false,
                createdAt = now,
            )

            mockMvc.perform(
                delete("/api/employees/emp-001")
                    .with(csrf())
                    .with(user("admin-user").roles("SUPER_ADMIN")),
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.id").value("emp-001"))
                .andExpect(jsonPath("$.isActive").value(false))
        }
    }
}
