package com.lms.domain.model.user

import com.lms.domain.common.DomainContext
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.Tag
import java.time.Instant

@Tag("TC-USER-001")
class UserTest :
    StringSpec({
        val context = DomainContext(userId = "admin", userName = "관리자", requestedAt = Instant.now())

        "유효한 데이터로 User 생성 성공" {
            val user = User.create(
                email = Email("test@example.com"),
                password = Password("encoded-password"),
                role = Role.EMPLOYEE,
                createdAt = Instant.now()
            )
            user.id.value shouldNotBe ""
            user.email.value shouldBe "test@example.com"
            user.role shouldBe Role.EMPLOYEE
            user.isActive shouldBe true
            user.lastLoginAt shouldBe null
        }

        "로그인 시 lastLoginAt 갱신" {
            val user = User.create(Email("test@example.com"), Password("pw"), Role.EMPLOYEE, Instant.now())
            val updated = user.updateLastLoginAt(context)
            updated.lastLoginAt shouldNotBe null
            updated.lastLoginAt shouldBe context.requestedAt
        }

        "사용자 비활성화" {
            val user = User.create(Email("test@example.com"), Password("pw"), Role.EMPLOYEE, Instant.now())
            val deactivated = user.deactivate(context)
            deactivated.isActive shouldBe false
        }
    })
