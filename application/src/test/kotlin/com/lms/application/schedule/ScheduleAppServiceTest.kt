package com.lms.application.schedule

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.WorkScheduleException
import com.lms.domain.model.employee.Employee
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeName
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.employee.EmployeeType
import com.lms.domain.model.employee.RemainingLeave
import com.lms.domain.model.schedule.WorkDate
import com.lms.domain.model.schedule.WorkSchedule
import com.lms.domain.model.schedule.WorkScheduleId
import com.lms.domain.model.schedule.WorkScheduleRepository
import com.lms.domain.model.schedule.WorkTime
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.UserId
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
import java.time.LocalTime

@Tag("TC-SCH")
class ScheduleAppServiceTest :
    StringSpec({

        val workScheduleRepository = mockk<WorkScheduleRepository>()
        val employeeRepository = mockk<EmployeeRepository>()

        val createService = CreateWorkScheduleAppService(workScheduleRepository, employeeRepository)
        val updateService = UpdateWorkScheduleAppService(workScheduleRepository)
        val deleteService = DeleteWorkScheduleAppService(workScheduleRepository)

        val employeeId = EmployeeId("emp-001")
        val storeId = StoreId("store-001")
        val scheduleId = WorkScheduleId("sch-001")
        val now = Instant.now()
        val workDate = LocalDate.of(2026, 3, 16)
        val context = DomainContext(userId = "user-001", userName = "관리자", requestedAt = now)

        val activeEmployee = Employee.reconstruct(
            id = employeeId,
            userId = UserId("user-001"),
            name = EmployeeName("홍길동"),
            employeeType = EmployeeType.REGULAR,
            storeId = storeId,
            remainingLeave = RemainingLeave(BigDecimal("15.0")),
            isActive = true,
            createdAt = now
        )

        val existingSchedule = WorkSchedule.reconstruct(
            id = scheduleId,
            employeeId = employeeId,
            storeId = storeId,
            workDate = WorkDate(workDate),
            workTime = WorkTime(startTime = LocalTime.of(9, 0), endTime = LocalTime.of(18, 0)),
            isConfirmed = false,
            createdAt = now
        )

        @Tag("TC-SCH-001-01")
        "정상 근무 일정 등록" {
            every { employeeRepository.findById(employeeId) } returns activeEmployee
            every { workScheduleRepository.findByEmployeeIdAndWorkDate(employeeId, workDate) } returns null
            every { workScheduleRepository.save(any()) } answers { firstArg() }

            val result = createService.execute(
                CreateWorkScheduleCommand(
                    employeeId = employeeId.value,
                    storeId = storeId.value,
                    workDate = workDate,
                    startTime = LocalTime.of(9, 0),
                    endTime = LocalTime.of(18, 0)
                )
            )

            result.employeeId shouldBe employeeId.value
            result.storeId shouldBe storeId.value
            result.workDate shouldBe workDate
            result.startTime shouldBe LocalTime.of(9, 0)
            result.endTime shouldBe LocalTime.of(18, 0)
            result.isConfirmed shouldBe false

            verify { workScheduleRepository.save(any()) }
        }

        @Tag("TC-SCH-001-02")
        "동일 날짜 중복 일정 등록 시도" {
            every { employeeRepository.findById(employeeId) } returns activeEmployee
            every { workScheduleRepository.findByEmployeeIdAndWorkDate(employeeId, workDate) } returns existingSchedule

            val exception = shouldThrow<WorkScheduleException> {
                createService.execute(
                    CreateWorkScheduleCommand(
                        employeeId = employeeId.value,
                        storeId = storeId.value,
                        workDate = workDate,
                        startTime = LocalTime.of(10, 0),
                        endTime = LocalTime.of(19, 0)
                    )
                )
            }
            exception.errorCode shouldBe ErrorCode.SCH003
        }

        @Tag("TC-SCH-002-01")
        "정상 근무 일정 수정" {
            every { workScheduleRepository.findById(scheduleId) } returns existingSchedule
            every { workScheduleRepository.save(any()) } answers { firstArg() }

            val result = updateService.execute(
                UpdateWorkScheduleCommand(
                    scheduleId = scheduleId.value,
                    workDate = null,
                    startTime = LocalTime.of(10, 0),
                    endTime = LocalTime.of(19, 0)
                ),
                context
            )

            result.startTime shouldBe LocalTime.of(10, 0)
            result.endTime shouldBe LocalTime.of(19, 0)

            verify { workScheduleRepository.save(any()) }
        }

        @Tag("TC-SCH-003-01")
        "정상 근무 일정 삭제" {
            every { workScheduleRepository.findById(scheduleId) } returns existingSchedule
            justRun { workScheduleRepository.delete(any()) }

            deleteService.execute(DeleteWorkScheduleCommand(scheduleId = scheduleId.value))

            verify { workScheduleRepository.delete(any()) }
        }
    })
