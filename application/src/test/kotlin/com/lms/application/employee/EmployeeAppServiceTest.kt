package com.lms.application.employee

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.EmployeeException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.employee.Employee
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeName
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.employee.EmployeeType
import com.lms.domain.model.employee.RemainingLeave
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.store.StoreRepository
import com.lms.domain.model.user.Email
import com.lms.domain.model.user.Password
import com.lms.domain.model.user.Role
import com.lms.domain.model.user.User
import com.lms.domain.model.user.UserId
import com.lms.domain.model.user.UserRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Tag
import java.math.BigDecimal
import java.time.Instant

@Tag("TC-EMP")
class EmployeeAppServiceTest :
    StringSpec({

        val employeeRepository = mockk<EmployeeRepository>()
        val userRepository = mockk<UserRepository>()
        val storeRepository = mockk<StoreRepository>()

        val createService = CreateEmployeeAppService(employeeRepository, userRepository, storeRepository)
        val updateService = UpdateEmployeeAppService(employeeRepository)
        val deactivateService = DeactivateEmployeeAppService(employeeRepository, userRepository)
        val getService = GetEmployeeAppService(employeeRepository)

        val userId = UserId("user-001")
        val employeeId = EmployeeId("emp-001")
        val storeId = StoreId("store-001")
        val now = Instant.now()
        val context = DomainContext(userId = "user-001", userName = "관리자", requestedAt = now)

        val existingUser = User.reconstruct(
            id = userId,
            email = Email("test@example.com"),
            password = Password("encoded"),
            role = Role.EMPLOYEE,
            isActive = true,
            createdAt = now,
            lastLoginAt = null
        )

        val existingEmployee = Employee.reconstruct(
            id = employeeId,
            userId = userId,
            name = EmployeeName("홍길동"),
            employeeType = EmployeeType.REGULAR,
            storeId = storeId,
            remainingLeave = RemainingLeave(BigDecimal("15.0")),
            isActive = true,
            createdAt = now
        )

        @Tag("TC-EMP-001-01")
        "정규직 근로자 등록 성공" {
            every { userRepository.findById(userId) } returns existingUser
            every { employeeRepository.existsByUserId(userId) } returns false
            every { storeRepository.findById(storeId) } returns mockk()
            every { employeeRepository.save(any()) } answers { firstArg() }

            val result = createService.execute(
                CreateEmployeeCommand(
                    userId = userId.value,
                    name = "홍길동",
                    employeeType = "REGULAR",
                    storeId = storeId.value
                )
            )

            result.name shouldBe "홍길동"
            result.employeeType shouldBe "REGULAR"
            result.remainingLeave shouldBe BigDecimal("15.0")
            result.isActive shouldBe true

            verify { employeeRepository.save(any()) }
        }

        @Tag("TC-EMP-001-02")
        "중복 userId 등록 실패" {
            every { userRepository.findById(userId) } returns existingUser
            every { employeeRepository.existsByUserId(userId) } returns true

            val exception = shouldThrow<EmployeeException> {
                createService.execute(
                    CreateEmployeeCommand(
                        userId = userId.value,
                        name = "홍길동",
                        employeeType = "REGULAR",
                        storeId = null
                    )
                )
            }
            exception.errorCode shouldBe ErrorCode.EMP002
        }

        @Tag("TC-EMP-002-01")
        "근로자 이름 수정 성공" {
            every { employeeRepository.findById(employeeId) } returns existingEmployee
            every { employeeRepository.save(any()) } answers { firstArg() }

            val result = updateService.execute(
                UpdateEmployeeCommand(
                    employeeId = employeeId.value,
                    name = "김철수",
                    employeeType = null,
                    storeId = null
                ),
                context
            )

            result.name shouldBe "김철수"

            verify { employeeRepository.save(any()) }
        }

        @Tag("TC-EMP-002-04")
        "존재하지 않는 근로자 수정 실패" {
            every { employeeRepository.findById(EmployeeId("non-existent")) } returns null

            val exception = shouldThrow<EmployeeException> {
                updateService.execute(
                    UpdateEmployeeCommand(
                        employeeId = "non-existent",
                        name = "김철수",
                        employeeType = null,
                        storeId = null
                    ),
                    context
                )
            }
            exception.errorCode shouldBe ErrorCode.EMP001
        }

        @Tag("TC-EMP-003-01")
        "활성 근로자 비활성화 성공" {
            every { employeeRepository.findById(employeeId) } returns existingEmployee
            every { employeeRepository.save(any()) } answers { firstArg() }
            every { userRepository.findById(userId) } returns existingUser
            every { userRepository.save(any()) } answers { firstArg() }

            val result = deactivateService.execute(
                DeactivateEmployeeCommand(employeeId = employeeId.value),
                context
            )

            result.isActive shouldBe false

            verify { employeeRepository.save(any()) }
            verify { userRepository.save(any()) }
        }

        @Tag("TC-EMP-004-01")
        "근로자 상세 조회 성공" {
            every { employeeRepository.findById(employeeId) } returns existingEmployee

            val result = getService.execute(
                GetEmployeeCommand(employeeId = employeeId.value, storeId = null)
            )

            result.size shouldBe 1
            result[0].id shouldBe employeeId.value
            result[0].name shouldBe "홍길동"
            result[0].employeeType shouldBe "REGULAR"
        }
    })
