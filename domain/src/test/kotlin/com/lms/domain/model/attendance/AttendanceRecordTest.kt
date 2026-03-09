package com.lms.domain.model.attendance

import com.lms.domain.common.DomainContext
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.schedule.WorkScheduleId
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.Tag
import java.time.Instant
import java.time.LocalDate

@Tag("TC-ATT")
class AttendanceRecordTest :
    StringSpec({
        val context = DomainContext(userId = "admin", userName = "관리자", requestedAt = Instant.now())
        val today = LocalDate.now()

        fun createCheckIn(
            employeeId: String = "emp-001",
            workScheduleId: String? = null,
            checkInTime: Instant = Instant.now()
        ) = AttendanceRecord.checkIn(
            employeeId = EmployeeId(employeeId),
            workScheduleId = workScheduleId?.let { WorkScheduleId(it) },
            attendanceDate = today,
            checkInTime = checkInTime,
            createdAt = Instant.now()
        )

        @Tag("TC-ATT-001-01")
        "정상 출근 기록 생성" {
            val record = createCheckIn(workScheduleId = "sch-001")
            record.status shouldBe AttendanceStatus.PENDING
            record.workScheduleId shouldBe WorkScheduleId("sch-001")
            record.attendanceTime.checkOutTime shouldBe null
            record.attendanceDate shouldBe today
        }

        @Tag("TC-ATT-001-03")
        "workScheduleId 없이 출근" {
            val record = createCheckIn(workScheduleId = null)
            record.workScheduleId shouldBe null
        }

        @Tag("TC-ATT-002-01")
        "정상 퇴근 처리" {
            val record = createCheckIn()
            val checkOutTime = Instant.now()
            val checkedOut = record.checkOut(context, checkOutTime, null)
            checkedOut.attendanceTime.checkOutTime shouldNotBe null
            checkedOut.status shouldNotBe AttendanceStatus.PENDING
        }

        @Tag("TC-ATT-003-01")
        "출퇴근 기록 수정" {
            val record = createCheckIn()
            val adjustedCheckIn = Instant.parse("2026-03-10T00:00:00Z")
            val adjusted = record.adjust(context, adjustedCheckIn, null, "출근 시각 오류 정정")
            adjusted.attendanceTime.checkInTime shouldBe adjustedCheckIn
            adjusted.note shouldBe "출근 시각 오류 정정"
        }
    })
