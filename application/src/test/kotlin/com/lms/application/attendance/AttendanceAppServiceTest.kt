package com.lms.application.attendance

import com.lms.domain.exception.AttendanceException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.attendance.AttendanceRecord
import com.lms.domain.model.attendance.AttendanceRecordId
import com.lms.domain.model.attendance.AttendanceRecordRepository
import com.lms.domain.model.attendance.AttendanceStatus
import com.lms.domain.model.attendance.AttendanceTime
import com.lms.domain.model.employee.Employee
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeName
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.employee.EmployeeType
import com.lms.domain.model.employee.RemainingLeave
import com.lms.domain.model.schedule.WorkScheduleRepository
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.UserId
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Tag
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Tag("TC-ATT")
class AttendanceAppServiceTest :
    StringSpec({

        val attendanceRecordRepository = mockk<AttendanceRecordRepository>()
        val employeeRepository = mockk<EmployeeRepository>()
        val workScheduleRepository = mockk<WorkScheduleRepository>()

        val checkInService = CheckInAppService(attendanceRecordRepository, workScheduleRepository, employeeRepository)
        val checkOutService = CheckOutAppService(attendanceRecordRepository, workScheduleRepository)

        val employeeId = EmployeeId("emp-001")
        val now = Instant.now()
        val today = LocalDate.now()

        val activeEmployee = Employee.reconstruct(
            id = employeeId,
            userId = UserId("user-001"),
            name = EmployeeName("홍길동"),
            employeeType = EmployeeType.REGULAR,
            storeId = StoreId("store-001"),
            remainingLeave = RemainingLeave(BigDecimal("15.0")),
            isActive = true,
            createdAt = now
        )

        val existingRecord = AttendanceRecord.reconstruct(
            id = AttendanceRecordId("att-001"),
            employeeId = employeeId,
            workScheduleId = null,
            attendanceDate = today,
            attendanceTime = AttendanceTime(checkInTime = now, checkOutTime = null),
            status = AttendanceStatus.PENDING,
            note = null,
            createdAt = now
        )

        @Tag("TC-ATT-001-01")
        "정상 출근 기록 생성" {
            every { employeeRepository.findById(employeeId) } returns activeEmployee
            every { attendanceRecordRepository.findByEmployeeIdAndDate(employeeId, any()) } returns null
            every { workScheduleRepository.findByEmployeeIdAndWorkDate(employeeId, any()) } returns null
            every { attendanceRecordRepository.save(any()) } answers { firstArg() }

            val result = checkInService.execute(CheckInCommand(employeeId = employeeId.value))

            result.employeeId shouldBe employeeId.value
            result.status shouldBe "PENDING"
            result.checkInTime shouldNotBe null
            result.checkOutTime shouldBe null

            verify { attendanceRecordRepository.save(any()) }
        }

        @Tag("TC-ATT-001-02")
        "중복 출근 에러" {
            every { employeeRepository.findById(employeeId) } returns activeEmployee
            every { attendanceRecordRepository.findByEmployeeIdAndDate(employeeId, any()) } returns existingRecord

            val exception = shouldThrow<AttendanceException> {
                checkInService.execute(CheckInCommand(employeeId = employeeId.value))
            }
            exception.errorCode shouldBe ErrorCode.ATT002
        }

        @Tag("TC-ATT-002-01")
        "정상 퇴근 처리" {
            every { attendanceRecordRepository.findByEmployeeIdAndDate(employeeId, any()) } returns existingRecord
            every { workScheduleRepository.findById(any()) } returns null
            every { attendanceRecordRepository.save(any()) } answers { firstArg() }

            val result = checkOutService.execute(CheckOutCommand(employeeId = employeeId.value))

            result.employeeId shouldBe employeeId.value
            result.checkOutTime shouldNotBe null

            verify { attendanceRecordRepository.save(any()) }
        }

        @Tag("TC-ATT-002-02")
        "출근 기록 없이 퇴근 실패" {
            every { attendanceRecordRepository.findByEmployeeIdAndDate(employeeId, any()) } returns null

            val exception = shouldThrow<AttendanceException> {
                checkOutService.execute(CheckOutCommand(employeeId = employeeId.value))
            }
            exception.errorCode shouldBe ErrorCode.ATT003
        }
    })
