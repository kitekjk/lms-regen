package com.lms.interfaces.web.controller

import com.lms.application.leave.ApproveLeaveRequestAppService
import com.lms.application.leave.CancelLeaveRequestAppService
import com.lms.application.leave.CreateLeaveRequestAppService
import com.lms.application.leave.GetLeaveRequestAppService
import com.lms.application.leave.LeaveRequestResult
import com.lms.application.leave.RejectLeaveRequestAppService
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant
import java.time.LocalDate

@WebMvcTest(LeaveRequestController::class)
@Tag("Integration")
class LeaveRequestControllerTest : StringSpec() {

    override fun extensions() = listOf(SpringExtension)

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var jwtTokenProvider: JwtTokenProvider

    @MockkBean
    lateinit var createLeaveRequestAppService: CreateLeaveRequestAppService

    @MockkBean
    lateinit var approveLeaveRequestAppService: ApproveLeaveRequestAppService

    @MockkBean
    lateinit var rejectLeaveRequestAppService: RejectLeaveRequestAppService

    @MockkBean
    lateinit var cancelLeaveRequestAppService: CancelLeaveRequestAppService

    @MockkBean
    lateinit var getLeaveRequestAppService: GetLeaveRequestAppService

    init {
        val now = Instant.parse("2026-03-10T09:00:00Z")

        "TC-LEAVE-001-04: 휴가 신청 성공" {
            every { createLeaveRequestAppService.execute(any()) } returns LeaveRequestResult(
                id = "leave-001",
                employeeId = "emp-001",
                leaveType = "ANNUAL",
                startDate = LocalDate.of(2026, 4, 1),
                endDate = LocalDate.of(2026, 4, 3),
                status = "PENDING",
                reason = "개인 사유",
                approvedBy = null,
                approvedAt = null,
                rejectionReason = null,
                createdAt = now,
            )

            mockMvc.perform(
                post("/api/leave-requests")
                    .with(csrf())
                    .with(user("employee-user").roles("EMPLOYEE"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "employeeId": "emp-001",
                            "leaveType": "ANNUAL",
                            "startDate": "2026-04-01",
                            "endDate": "2026-04-03",
                            "reason": "개인 사유"
                        }
                        """.trimIndent(),
                    ),
            )
                .andExpect(status().isCreated)
                .andExpect(jsonPath("$.id").value("leave-001"))
                .andExpect(jsonPath("$.employeeId").value("emp-001"))
                .andExpect(jsonPath("$.leaveType").value("ANNUAL"))
                .andExpect(jsonPath("$.startDate").value("2026-04-01"))
                .andExpect(jsonPath("$.endDate").value("2026-04-03"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.reason").value("개인 사유"))
        }

        "TC-LEAVE-002-01: 휴가 승인 성공" {
            mockkObject(SecurityUtils)
            every { SecurityUtils.getCurrentUserId() } returns "manager-user"
            every { approveLeaveRequestAppService.execute(any(), any()) } returns LeaveRequestResult(
                id = "leave-001",
                employeeId = "emp-001",
                leaveType = "ANNUAL",
                startDate = LocalDate.of(2026, 4, 1),
                endDate = LocalDate.of(2026, 4, 3),
                status = "APPROVED",
                reason = "개인 사유",
                approvedBy = "manager-user",
                approvedAt = now,
                rejectionReason = null,
                createdAt = now,
            )

            mockMvc.perform(
                put("/api/leave-requests/leave-001/approve")
                    .with(csrf())
                    .with(user("manager-user").roles("MANAGER")),
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.id").value("leave-001"))
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.approvedBy").value("manager-user"))
                .andExpect(jsonPath("$.approvedAt").exists())
        }

        "TC-LEAVE-005-01: 근로자별 휴가 목록 조회 성공" {
            every { getLeaveRequestAppService.execute(any()) } returns listOf(
                LeaveRequestResult(
                    id = "leave-001",
                    employeeId = "emp-001",
                    leaveType = "ANNUAL",
                    startDate = LocalDate.of(2026, 4, 1),
                    endDate = LocalDate.of(2026, 4, 3),
                    status = "APPROVED",
                    reason = "개인 사유",
                    approvedBy = "manager-user",
                    approvedAt = now,
                    rejectionReason = null,
                    createdAt = now,
                ),
                LeaveRequestResult(
                    id = "leave-002",
                    employeeId = "emp-001",
                    leaveType = "SICK",
                    startDate = LocalDate.of(2026, 5, 10),
                    endDate = LocalDate.of(2026, 5, 10),
                    status = "PENDING",
                    reason = "병가",
                    approvedBy = null,
                    approvedAt = null,
                    rejectionReason = null,
                    createdAt = now,
                ),
            )

            mockMvc.perform(
                get("/api/leave-requests")
                    .param("employeeId", "emp-001")
                    .with(user("employee-user").roles("EMPLOYEE")),
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("leave-001"))
                .andExpect(jsonPath("$[0].status").value("APPROVED"))
                .andExpect(jsonPath("$[1].id").value("leave-002"))
                .andExpect(jsonPath("$[1].status").value("PENDING"))
        }
    }
}
