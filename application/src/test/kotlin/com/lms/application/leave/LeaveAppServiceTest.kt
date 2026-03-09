package com.lms.application.leave

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.LeaveException
import com.lms.domain.model.employee.Employee
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeName
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.employee.EmployeeType
import com.lms.domain.model.employee.RemainingLeave
import com.lms.domain.model.leave.LeavePeriod
import com.lms.domain.model.leave.LeaveRequest
import com.lms.domain.model.leave.LeaveRequestId
import com.lms.domain.model.leave.LeaveRequestRepository
import com.lms.domain.model.leave.LeaveStatus
import com.lms.domain.model.leave.LeaveType
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.UserId
import com.lms.domain.service.LeavePolicyService
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Tag
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Tag("TC-LEAVE")
class LeaveAppServiceTest :
    StringSpec({

        val leaveRequestRepository = mockk<LeaveRequestRepository>()
        val employeeRepository = mockk<EmployeeRepository>()
        val leavePolicyService = mockk<LeavePolicyService>()

        val createService = CreateLeaveRequestAppService(leaveRequestRepository, employeeRepository, leavePolicyService)
        val approveService = ApproveLeaveRequestAppService(leaveRequestRepository, employeeRepository)
        val cancelService = CancelLeaveRequestAppService(leaveRequestRepository, employeeRepository)

        val employeeId = EmployeeId("emp-001")
        val userId = UserId("user-001")
        val leaveRequestId = LeaveRequestId("leave-001")
        val now = Instant.now()
        val context = DomainContext(userId = "manager-001", userName = "매니저", requestedAt = now)

        val startDate = LocalDate.now().plusDays(5)
        val endDate = LocalDate.now().plusDays(6)

        val regularEmployee = Employee.reconstruct(
            id = employeeId,
            userId = userId,
            name = EmployeeName("홍길동"),
            employeeType = EmployeeType.REGULAR,
            storeId = StoreId("store-001"),
            remainingLeave = RemainingLeave(BigDecimal("15.0")),
            isActive = true,
            createdAt = now
        )

        val pendingLeaveRequest = LeaveRequest.reconstruct(
            id = leaveRequestId,
            employeeId = employeeId,
            leaveType = LeaveType.ANNUAL,
            leavePeriod = LeavePeriod(startDate, endDate),
            status = LeaveStatus.PENDING,
            reason = "개인 사정",
            approvedBy = null,
            approvedAt = null,
            rejectionReason = null,
            createdAt = now
        )

        val approvedLeaveRequest = LeaveRequest.reconstruct(
            id = LeaveRequestId("leave-002"),
            employeeId = employeeId,
            leaveType = LeaveType.ANNUAL,
            leavePeriod = LeavePeriod(startDate, endDate),
            status = LeaveStatus.APPROVED,
            reason = "개인 사정",
            approvedBy = UserId("manager-001"),
            approvedAt = now,
            rejectionReason = null,
            createdAt = now
        )

        @Tag("TC-LEAVE-001-01")
        "정규직 연차 신청 성공" {
            every { employeeRepository.findById(employeeId) } returns regularEmployee
            every { leaveRequestRepository.findByEmployeeId(employeeId) } returns emptyList()
            justRun {
                leavePolicyService.validate(
                    employee = regularEmployee,
                    leavePeriod = any(),
                    leaveType = LeaveType.ANNUAL,
                    existingRequests = any(),
                    today = any()
                )
            }
            every { leaveRequestRepository.save(any()) } answers { firstArg() }

            val result = createService.execute(
                CreateLeaveRequestCommand(
                    employeeId = employeeId.value,
                    leaveType = "ANNUAL",
                    startDate = startDate,
                    endDate = endDate,
                    reason = "개인 사정"
                )
            )

            result.employeeId shouldBe employeeId.value
            result.leaveType shouldBe "ANNUAL"
            result.status shouldBe "PENDING"
            result.startDate shouldBe startDate
            result.endDate shouldBe endDate

            verify { leaveRequestRepository.save(any()) }
        }

        @Tag("TC-LEAVE-002-02")
        "PENDING이 아닌 상태 승인 시도 실패" {
            every { leaveRequestRepository.findById(any()) } returns approvedLeaveRequest

            val exception = shouldThrow<LeaveException> {
                approveService.execute(
                    ApproveLeaveRequestCommand(leaveRequestId = "leave-002"),
                    context
                )
            }
            exception.errorCode shouldBe ErrorCode.LEAVE002
        }

        @Tag("TC-LEAVE-004-01")
        "PENDING 상태 휴가 취소 성공" {
            every { leaveRequestRepository.findById(leaveRequestId) } returns pendingLeaveRequest
            every { leaveRequestRepository.save(any()) } answers { firstArg() }

            val result = cancelService.execute(
                CancelLeaveRequestCommand(leaveRequestId = leaveRequestId.value),
                context
            )

            result.status shouldBe "CANCELLED"

            verify { leaveRequestRepository.save(any()) }
        }
    })
