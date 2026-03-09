package com.lms.application.payroll

import com.lms.domain.exception.EmployeeException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.attendance.AttendanceRecordRepository
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.payroll.*
import com.lms.domain.model.schedule.WorkScheduleRepository
import com.lms.domain.service.PayrollCalculationEngine
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

data class CalculatePayrollCommand(val employeeId: String, val period: String, val hourlyRate: BigDecimal)

data class PayrollResult(
    val id: String,
    val employeeId: String,
    val period: String,
    val baseAmount: BigDecimal,
    val overtimeAmount: BigDecimal,
    val totalAmount: BigDecimal,
    val isPaid: Boolean,
    val calculatedAt: Instant
) {
    companion object {
        fun from(payroll: Payroll): PayrollResult = PayrollResult(
            id = payroll.id.value,
            employeeId = payroll.employeeId.value,
            period = payroll.period.value,
            baseAmount = payroll.amount.baseAmount,
            overtimeAmount = payroll.amount.overtimeAmount,
            totalAmount = payroll.amount.totalAmount,
            isPaid = payroll.isPaid,
            calculatedAt = payroll.calculatedAt
        )
    }
}

@Service
@Transactional
class CalculatePayrollAppService(
    private val payrollRepository: PayrollRepository,
    private val attendanceRecordRepository: AttendanceRecordRepository,
    private val workScheduleRepository: WorkScheduleRepository,
    private val payrollPolicyRepository: PayrollPolicyRepository,
    private val payrollDetailRepository: PayrollDetailRepository,
    private val employeeRepository: EmployeeRepository,
    private val payrollCalculationEngine: PayrollCalculationEngine
) {
    fun execute(command: CalculatePayrollCommand): PayrollResult {
        val employeeId = EmployeeId(command.employeeId)
        employeeRepository.findById(employeeId)
            ?: throw EmployeeException(ErrorCode.EMP001)

        val payrollPeriod = PayrollPeriod(command.period)
        val yearMonth = YearMonth.parse(command.period)
        val startDate = yearMonth.atDay(1)
        val endDate = yearMonth.atEndOfMonth()

        val records = attendanceRecordRepository.findByEmployeeIdAndDateRange(employeeId, startDate, endDate)
        val schedules = workScheduleRepository.findByEmployeeId(employeeId)
            .filter { it.workDate.value in startDate..endDate }
        val policies = payrollPolicyRepository.findEffectiveOn(LocalDate.now())

        val result = payrollCalculationEngine.calculate(
            attendanceRecords = records,
            schedules = schedules,
            policies = policies,
            hourlyRate = command.hourlyRate
        )

        val now = Instant.now()
        val payroll = Payroll.create(
            employeeId = employeeId,
            period = payrollPeriod,
            amount = PayrollAmount(
                baseAmount = result.baseAmount,
                overtimeAmount = result.overtimeAmount
            ),
            calculatedAt = now,
            createdAt = now
        )

        val savedPayroll = payrollRepository.save(payroll)

        val details = result.details.map { detail ->
            PayrollDetail(
                id = PayrollDetailId.generate(),
                payrollId = savedPayroll.id,
                workDate = detail.workDate,
                workType = detail.workType,
                hours = detail.hours,
                hourlyRate = detail.hourlyRate,
                multiplier = detail.multiplier,
                amount = detail.amount
            )
        }
        payrollDetailRepository.saveAll(details)

        return PayrollResult.from(savedPayroll)
    }
}
