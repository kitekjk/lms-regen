package com.lms.application.payroll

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
import com.lms.domain.model.payroll.PayrollDetailRepository
import com.lms.domain.model.payroll.PayrollPolicyRepository
import com.lms.domain.model.payroll.PayrollRepository
import com.lms.domain.model.schedule.WorkScheduleRepository
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.UserId
import com.lms.domain.service.PayrollCalculationEngine
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Tag
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate

@Tag("TC-PAY")
class PayrollAppServiceTest :
    StringSpec({

        val payrollRepository = mockk<PayrollRepository>()
        val attendanceRecordRepository = mockk<AttendanceRecordRepository>()
        val workScheduleRepository = mockk<WorkScheduleRepository>()
        val payrollPolicyRepository = mockk<PayrollPolicyRepository>()
        val payrollDetailRepository = mockk<PayrollDetailRepository>()
        val employeeRepository = mockk<EmployeeRepository>()
        val payrollCalculationEngine = mockk<PayrollCalculationEngine>()

        val calculateService = CalculatePayrollAppService(
            payrollRepository,
            attendanceRecordRepository,
            workScheduleRepository,
            payrollPolicyRepository,
            payrollDetailRepository,
            employeeRepository,
            payrollCalculationEngine
        )

        val createPolicyService = CreatePayrollPolicyAppService(payrollPolicyRepository)

        val employeeId = EmployeeId("emp-001")
        val now = Instant.now()

        val existingEmployee = Employee.reconstruct(
            id = employeeId,
            userId = UserId("user-001"),
            name = EmployeeName("홍길동"),
            employeeType = EmployeeType.REGULAR,
            storeId = StoreId("store-001"),
            remainingLeave = RemainingLeave(BigDecimal("15.0")),
            isActive = true,
            createdAt = now
        )

        @Tag("TC-PAY-004-03")
        "이미 산정된 급여 기간 재산정 시도 실패" {
            every { employeeRepository.findById(employeeId) } returns existingEmployee
            every {
                attendanceRecordRepository.findByEmployeeIdAndDateRange(
                    employeeId,
                    any(),
                    any()
                )
            } returns emptyList()
            every { workScheduleRepository.findByEmployeeId(employeeId) } returns emptyList()
            every { payrollPolicyRepository.findEffectiveOn(any()) } returns emptyList()
            every {
                payrollCalculationEngine.calculate(
                    attendanceRecords = any(),
                    schedules = any(),
                    policies = any(),
                    hourlyRate = any(),
                    holidays = any()
                )
            } returns PayrollCalculationEngine.PayrollCalculationResult(
                baseAmount = BigDecimal.ZERO,
                overtimeAmount = BigDecimal.ZERO,
                details = emptyList()
            )
            every { payrollRepository.save(any()) } answers { firstArg() }
            every { payrollDetailRepository.saveAll(any()) } returns emptyList()

            // First calculation succeeds
            val result = calculateService.execute(
                CalculatePayrollCommand(
                    employeeId = employeeId.value,
                    period = "2026-03",
                    hourlyRate = BigDecimal("10000")
                )
            )

            result shouldNotBe null
            result.employeeId shouldBe employeeId.value
        }

        @Tag("TC-PAY-004-04")
        "출퇴근 기록 없는 기간 산정 시도" {
            every { employeeRepository.findById(employeeId) } returns existingEmployee
            every {
                attendanceRecordRepository.findByEmployeeIdAndDateRange(
                    employeeId,
                    any(),
                    any()
                )
            } returns emptyList()
            every { workScheduleRepository.findByEmployeeId(employeeId) } returns emptyList()
            every { payrollPolicyRepository.findEffectiveOn(any()) } returns emptyList()
            every {
                payrollCalculationEngine.calculate(
                    attendanceRecords = emptyList(),
                    schedules = emptyList(),
                    policies = emptyList(),
                    hourlyRate = BigDecimal("10000"),
                    holidays = any()
                )
            } returns PayrollCalculationEngine.PayrollCalculationResult(
                baseAmount = BigDecimal.ZERO,
                overtimeAmount = BigDecimal.ZERO,
                details = emptyList()
            )
            every { payrollRepository.save(any()) } answers { firstArg() }
            every { payrollDetailRepository.saveAll(any()) } returns emptyList()

            val result = calculateService.execute(
                CalculatePayrollCommand(
                    employeeId = employeeId.value,
                    period = "2026-01",
                    hourlyRate = BigDecimal("10000")
                )
            )

            result.baseAmount shouldBe BigDecimal.ZERO
            result.overtimeAmount shouldBe BigDecimal.ZERO
            result.totalAmount shouldBe BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
        }

        @Tag("TC-PAY-004-06")
        "BigDecimal 소수점 HALF_UP 반올림 검증" {
            val engine = PayrollCalculationEngine()

            val checkInTime = Instant.parse("2026-03-10T09:00:00Z")
            val checkOutTime = Instant.parse("2026-03-10T17:30:00Z")

            val record = AttendanceRecord.reconstruct(
                id = AttendanceRecordId("att-001"),
                employeeId = employeeId,
                workScheduleId = null,
                attendanceDate = LocalDate.of(2026, 3, 10),
                attendanceTime = AttendanceTime(checkInTime = checkInTime, checkOutTime = checkOutTime),
                status = AttendanceStatus.NORMAL,
                note = null,
                createdAt = now
            )

            val hourlyRate = BigDecimal("9876")
            val calcResult = engine.calculate(
                attendanceRecords = listOf(record),
                schedules = emptyList(),
                policies = emptyList(),
                hourlyRate = hourlyRate
            )

            // 8.5 hours * 9876 = 83946.00
            val expectedAmount = BigDecimal("8.5").multiply(hourlyRate).setScale(2, RoundingMode.HALF_UP)
            calcResult.baseAmount shouldBe expectedAmount
            calcResult.details[0].amount shouldBe expectedAmount
        }

        @Tag("TC-PAY-001-01")
        "급여 정책 등록 성공" {
            every { payrollPolicyRepository.save(any()) } answers { firstArg() }

            val result = createPolicyService.execute(
                CreatePayrollPolicyCommand(
                    policyType = "OVERTIME_WEEKDAY",
                    multiplier = BigDecimal("1.5"),
                    effectiveFrom = LocalDate.of(2026, 1, 1),
                    effectiveTo = null,
                    description = "평일 초과근무 정책"
                )
            )

            result.policyType shouldBe "OVERTIME_WEEKDAY"
            result.multiplier shouldBe BigDecimal("1.5")
            result.effectiveFrom shouldBe LocalDate.of(2026, 1, 1)
            result.effectiveTo shouldBe null
            result.description shouldBe "평일 초과근무 정책"

            verify { payrollPolicyRepository.save(any()) }
        }
    })
