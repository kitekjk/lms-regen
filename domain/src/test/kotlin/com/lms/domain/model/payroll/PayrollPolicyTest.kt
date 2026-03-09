package com.lms.domain.model.payroll

import com.lms.domain.common.DomainContext
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Tag
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Tag("TC-PAY")
class PayrollPolicyTest :
    StringSpec({
        val now = Instant.now()
        val todayUtc = LocalDate.ofInstant(now, ZoneOffset.UTC)
        val context = DomainContext(userId = "admin", userName = "관리자", requestedAt = now)

        fun createPolicy(
            type: PolicyType = PolicyType.NIGHT_SHIFT,
            multiplier: BigDecimal = BigDecimal("1.5"),
            from: LocalDate = todayUtc.minusDays(1),
            to: LocalDate? = null
        ) = PayrollPolicy.create(
            policyType = type,
            multiplier = PolicyMultiplier(multiplier),
            effectivePeriod = PolicyEffectivePeriod(from, to),
            description = "테스트 정책",
            createdAt = Instant.now()
        )

        @Tag("TC-PAY-001-01")
        "급여 정책 등록 성공" {
            val policy = createPolicy()
            policy.policyType shouldBe PolicyType.NIGHT_SHIFT
            policy.multiplier.value shouldBe BigDecimal("1.5")
        }

        "특정 날짜에 유효한 정책 확인" {
            val policy = createPolicy(from = LocalDate.of(2026, 1, 1), to = LocalDate.of(2026, 12, 31))
            policy.isEffectiveOn(LocalDate.of(2026, 6, 15)) shouldBe true
            policy.isEffectiveOn(LocalDate.of(2027, 1, 1)) shouldBe false
        }

        "무기한 정책 유효성 확인" {
            val policy = createPolicy(from = LocalDate.of(2026, 1, 1), to = null)
            policy.isEffectiveOn(LocalDate.of(2030, 12, 31)) shouldBe true
        }

        "정책 배율 수정" {
            val policy = createPolicy(from = todayUtc.minusDays(1), to = null)
            val updated = policy.updateMultiplier(context, PolicyMultiplier(BigDecimal("2.0")))
            updated.multiplier.value shouldBe BigDecimal("2.0")
        }
    })
