package com.lms.infrastructure.persistence.repository

import com.lms.domain.model.payroll.PolicyType
import com.lms.infrastructure.persistence.entity.JpaPayrollPolicy
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate

interface SpringDataPayrollPolicyRepository : JpaRepository<JpaPayrollPolicy, String> {
    fun findByPolicyType(policyType: PolicyType): List<JpaPayrollPolicy>

    @Query(
        """
        SELECT p FROM JpaPayrollPolicy p
        WHERE p.effectiveFrom <= :date
        AND (p.effectiveTo IS NULL OR p.effectiveTo >= :date)
        """,
    )
    fun findEffectiveOn(@Param("date") date: LocalDate): List<JpaPayrollPolicy>
}
