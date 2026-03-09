package com.lms.domain.service

import com.lms.domain.exception.DomainException
import com.lms.domain.model.employee.Employee
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeName
import com.lms.domain.model.employee.EmployeeType
import com.lms.domain.model.employee.RemainingLeave
import com.lms.domain.model.leave.LeavePeriod
import com.lms.domain.model.leave.LeaveType
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.UserId
import io.kotest.assertions.throwables.shouldNotThrow
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import org.junit.jupiter.api.Tag
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Tag("TC-LEAVE-001")
class LeavePolicyServiceTest :
    StringSpec({
        val service = LeavePolicyService()
        val today = LocalDate.now()
        val futureStart = today.plusDays(10)
        val futureEnd = today.plusDays(12)

        fun createEmployee(type: EmployeeType = EmployeeType.REGULAR, leave: BigDecimal = BigDecimal("15.0")) =
            Employee.reconstruct(
                id = EmployeeId("emp-001"),
                userId = UserId("user-001"),
                name = EmployeeName("홍길동"),
                employeeType = type,
                storeId = StoreId("store-1"),
                remainingLeave = RemainingLeave(leave),
                isActive = true,
                createdAt = Instant.now()
            )

        @Tag("TC-LEAVE-001-01")
        "정규직 연차 신청 성공 - 충분한 잔여 연차" {
            val employee = createEmployee(EmployeeType.REGULAR, BigDecimal("10.0"))
            shouldNotThrow<DomainException> {
                service.validate(
                    employee,
                    LeavePeriod(futureStart, futureEnd),
                    LeaveType.ANNUAL,
                    emptyList(),
                    today
                )
            }
        }

        @Tag("TC-LEAVE-001-02")
        "잔여 연차 부족 시 신청 실패" {
            val employee = createEmployee(EmployeeType.IRREGULAR, BigDecimal("2.0"))
            shouldThrow<DomainException> {
                service.validate(
                    employee,
                    LeavePeriod(futureStart, futureEnd),
                    LeaveType.ANNUAL,
                    emptyList(),
                    today
                )
            }
        }

        @Tag("TC-LEAVE-001-03")
        "과거 날짜 신청 시 실패" {
            val employee = createEmployee()
            val pastStart = today.minusDays(5)
            val pastEnd = today.minusDays(3)
            shouldThrow<DomainException> {
                service.validate(
                    employee,
                    LeavePeriod(pastStart, pastEnd),
                    LeaveType.ANNUAL,
                    emptyList(),
                    today
                )
            }
        }
    })
