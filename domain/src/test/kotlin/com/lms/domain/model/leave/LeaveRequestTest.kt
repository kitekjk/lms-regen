package com.lms.domain.model.leave

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.LeaveException
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.user.UserId
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Tag
import java.time.Instant
import java.time.LocalDate

@Tag("TC-LEAVE")
class LeaveRequestTest :
    StringSpec({
        val context = DomainContext(userId = "admin", userName = "관리자", requestedAt = Instant.now())

        fun createLeave(status: LeaveStatus = LeaveStatus.PENDING) = LeaveRequest.create(
            employeeId = EmployeeId("emp-001"),
            leaveType = LeaveType.ANNUAL,
            leavePeriod = LeavePeriod(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 3)),
            reason = "개인 사유",
            createdAt = Instant.now()
        )

        @Tag("TC-LEAVE-001-01")
        "휴가 신청 성공 - PENDING 상태" {
            val leave = createLeave()
            leave.status shouldBe LeaveStatus.PENDING
            leave.leavePeriod.dayCount() shouldBe 3
        }

        @Tag("TC-LEAVE-002-02")
        "PENDING이 아닌 상태 승인 시도 실패" {
            val leave = createLeave().approve(context)
            shouldThrow<LeaveException> { leave.approve(context) }
        }

        @Tag("TC-LEAVE-003-03")
        "PENDING이 아닌 상태 반려 시도 실패" {
            val leave = createLeave().approve(context)
            shouldThrow<LeaveException> { leave.reject(context, "사유") }
        }

        @Tag("TC-LEAVE-004-01")
        "PENDING 상태 휴가 취소 성공" {
            val leave = createLeave()
            val cancelled = leave.cancel(context)
            cancelled.status shouldBe LeaveStatus.CANCELLED
        }

        @Tag("TC-LEAVE-004-03")
        "REJECTED 상태 휴가 취소 시도 실패" {
            val leave = createLeave().reject(context, "인원 부족")
            shouldThrow<LeaveException> { leave.cancel(context) }
        }

        "휴가 승인 성공" {
            val leave = createLeave()
            val approved = leave.approve(context)
            approved.status shouldBe LeaveStatus.APPROVED
            approved.approvedBy shouldBe UserId(context.userId)
            approved.approvedAt shouldBe context.requestedAt
        }

        "휴가 반려 성공" {
            val leave = createLeave()
            val rejected = leave.reject(context, "인원 부족")
            rejected.status shouldBe LeaveStatus.REJECTED
            rejected.rejectionReason shouldBe "인원 부족"
        }
    })
