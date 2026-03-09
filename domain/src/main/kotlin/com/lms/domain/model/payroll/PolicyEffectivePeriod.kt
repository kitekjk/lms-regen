package com.lms.domain.model.payroll

import java.time.LocalDate

data class PolicyEffectivePeriod(val effectiveFrom: LocalDate, val effectiveTo: LocalDate?) {
    fun isEffectiveOn(date: LocalDate): Boolean {
        if (date.isBefore(effectiveFrom)) return false
        if (effectiveTo != null && date.isAfter(effectiveTo)) return false
        return true
    }

    fun overlapsWith(other: PolicyEffectivePeriod): Boolean {
        val thisEnd = effectiveTo ?: LocalDate.MAX
        val otherEnd = other.effectiveTo ?: LocalDate.MAX
        return !effectiveFrom.isAfter(otherEnd) && !thisEnd.isBefore(other.effectiveFrom)
    }
}
