package com.lms.domain.model.employee

import com.lms.domain.common.DomainContext
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.UserId
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.Tag
import java.math.BigDecimal
import java.time.Instant

@Tag("TC-EMP")
class EmployeeTest :
    StringSpec({
        val context = DomainContext(userId = "admin", userName = "관리자", requestedAt = Instant.now())

        fun createEmployee(type: EmployeeType = EmployeeType.REGULAR, storeId: StoreId? = StoreId("store-1")) =
            Employee.create(
                userId = UserId("user-123"),
                name = EmployeeName("홍길동"),
                employeeType = type,
                storeId = storeId,
                createdAt = Instant.now()
            )

        @Tag("TC-EMP-001-01")
        "정규직 근로자 등록 시 초기 연차 15.0" {
            val emp = createEmployee(EmployeeType.REGULAR)
            emp.remainingLeave.value shouldBe BigDecimal("15.0")
            emp.isActive shouldBe true
            emp.id.value shouldNotBe ""
        }

        @Tag("TC-EMP-001-03")
        "아르바이트 근로자 등록 시 초기 연차 0.0" {
            val emp = createEmployee(EmployeeType.PART_TIME)
            emp.remainingLeave.value shouldBe BigDecimal("0.0")
        }

        @Tag("TC-EMP-001-04")
        "계약직 근로자 등록 시 초기 연차 11.0" {
            val emp = createEmployee(EmployeeType.IRREGULAR)
            emp.remainingLeave.value shouldBe BigDecimal("11.0")
        }

        @Tag("TC-EMP-002-01")
        "근로자 이름 수정 성공" {
            val emp = createEmployee()
            val updated = emp.changeName(context, EmployeeName("김철수"))
            updated.name.value shouldBe "김철수"
        }

        @Tag("TC-EMP-002-02")
        "근로자 유형 변경 성공" {
            val emp = createEmployee(EmployeeType.REGULAR)
            val updated = emp.changeType(context, EmployeeType.PART_TIME)
            updated.employeeType shouldBe EmployeeType.PART_TIME
        }

        @Tag("TC-EMP-002-03")
        "매장 배정 변경 성공" {
            val emp = createEmployee(storeId = StoreId("store-A"))
            val updated = emp.assignStore(context, StoreId("store-B"))
            updated.storeId shouldBe StoreId("store-B")
        }

        @Tag("TC-EMP-003-01")
        "활성 근로자 비활성화 성공" {
            val emp = createEmployee()
            val deactivated = emp.deactivate(context)
            deactivated.isActive shouldBe false
        }

        "연차 차감" {
            val emp = createEmployee(EmployeeType.REGULAR)
            val deducted = emp.deductLeave(context, BigDecimal("3.0"))
            deducted.remainingLeave.value shouldBe BigDecimal("12.0")
        }

        "연차 복구" {
            val emp = createEmployee(EmployeeType.REGULAR)
            val deducted = emp.deductLeave(context, BigDecimal("3.0"))
            val restored = deducted.restoreLeave(context, BigDecimal("3.0"))
            restored.remainingLeave.value shouldBe BigDecimal("15.0")
        }
    })
