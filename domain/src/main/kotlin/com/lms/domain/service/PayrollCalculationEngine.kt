package com.lms.domain.service

import com.lms.domain.model.attendance.AttendanceRecord
import com.lms.domain.model.payroll.*
import com.lms.domain.model.schedule.WorkDate
import com.lms.domain.model.schedule.WorkSchedule
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

class PayrollCalculationEngine {

    fun calculate(
        attendanceRecords: List<AttendanceRecord>,
        schedules: List<WorkSchedule>,
        policies: List<PayrollPolicy>,
        hourlyRate: BigDecimal,
        holidays: Set<LocalDate> = emptySet()
    ): PayrollCalculationResult {
        val details = mutableListOf<PayrollDetailData>()
        var totalBase = BigDecimal.ZERO
        var totalOvertime = BigDecimal.ZERO

        for (record in attendanceRecords) {
            val workHours = record.attendanceTime.calculateWorkHours() ?: continue
            val hours = BigDecimal.valueOf(workHours)
            val date = record.attendanceDate

            val schedule = schedules.find {
                it.workDate.value == date && it.employeeId == record.employeeId
            }

            val workType = determineWorkType(date, record, schedule, holidays)
            val multiplier = findMultiplier(workType, date, policies)
            val amount = hours.multiply(hourlyRate).multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP)

            val scheduledHours = schedule?.workTime?.workHours()?.let { BigDecimal.valueOf(it) }
                ?: BigDecimal.ZERO

            if (hours > scheduledHours && scheduledHours > BigDecimal.ZERO) {
                val baseHours = scheduledHours
                val overtimeHours = hours.subtract(scheduledHours)
                val baseAmount = baseHours.multiply(hourlyRate).setScale(2, RoundingMode.HALF_UP)
                val overtimeAmount = overtimeHours.multiply(hourlyRate).multiply(multiplier)
                    .setScale(2, RoundingMode.HALF_UP)
                totalBase = totalBase.add(baseAmount)
                totalOvertime = totalOvertime.add(overtimeAmount)
            } else {
                totalBase = totalBase.add(amount)
            }

            details.add(
                PayrollDetailData(
                    workDate = date,
                    workType = workType,
                    hours = hours,
                    hourlyRate = hourlyRate,
                    multiplier = multiplier,
                    amount = amount
                )
            )
        }

        return PayrollCalculationResult(
            baseAmount = totalBase,
            overtimeAmount = totalOvertime,
            details = details
        )
    }

    private fun determineWorkType(
        date: LocalDate,
        record: AttendanceRecord,
        schedule: WorkSchedule?,
        holidays: Set<LocalDate>
    ): WorkType {
        if (date in holidays) return WorkType.HOLIDAY

        val workDate = WorkDate(date)
        if (workDate.isWeekend()) return WorkType.WEEKEND

        val checkInLocal = LocalTime.ofInstant(record.attendanceTime.checkInTime, ZoneOffset.UTC)
        if (checkInLocal.isAfter(LocalTime.of(22, 0)) || checkInLocal.isBefore(LocalTime.of(6, 0))) {
            return WorkType.NIGHT
        }

        return WorkType.WEEKDAY
    }

    private fun findMultiplier(workType: WorkType, date: LocalDate, policies: List<PayrollPolicy>): BigDecimal {
        val policyType = when (workType) {
            WorkType.HOLIDAY -> PolicyType.OVERTIME_HOLIDAY
            WorkType.WEEKEND -> PolicyType.OVERTIME_WEEKEND
            WorkType.NIGHT -> PolicyType.NIGHT_SHIFT
            WorkType.WEEKDAY -> PolicyType.OVERTIME_WEEKDAY
        }

        return policies
            .filter { it.policyType == policyType && it.isEffectiveOn(date) }
            .maxByOrNull { it.createdAt }
            ?.multiplier?.value
            ?: BigDecimal.ONE
    }

    data class PayrollDetailData(
        val workDate: LocalDate,
        val workType: WorkType,
        val hours: BigDecimal,
        val hourlyRate: BigDecimal,
        val multiplier: BigDecimal,
        val amount: BigDecimal
    )

    data class PayrollCalculationResult(
        val baseAmount: BigDecimal,
        val overtimeAmount: BigDecimal,
        val details: List<PayrollDetailData>
    )
}
