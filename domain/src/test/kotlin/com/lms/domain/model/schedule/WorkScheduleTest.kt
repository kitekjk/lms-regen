package com.lms.domain.model.schedule

import com.lms.domain.common.DomainContext
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.store.StoreId
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Tag
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

@Tag("TC-SCH")
class WorkScheduleTest :
    StringSpec({
        val context = DomainContext(userId = "admin", userName = "관리자", requestedAt = Instant.now())

        fun createSchedule(confirmed: Boolean = false) = WorkSchedule.create(
            employeeId = EmployeeId("emp-001"),
            storeId = StoreId("store-001"),
            workDate = WorkDate(LocalDate.of(2026, 3, 10)),
            workTime = WorkTime(LocalTime.of(9, 0), LocalTime.of(18, 0)),
            createdAt = Instant.now()
        )

        @Tag("TC-SCH-001-01")
        "정상 근무 일정 등록" {
            val schedule = createSchedule()
            schedule.isConfirmed shouldBe false
            schedule.workDate.value shouldBe LocalDate.of(2026, 3, 10)
        }

        @Tag("TC-SCH-002-01")
        "근무 일정 시간 수정" {
            val schedule = createSchedule()
            val updated = schedule.updateTime(
                context,
                workDate = null,
                workTime = WorkTime(LocalTime.of(10, 0), LocalTime.of(19, 0))
            )
            updated.workTime.startTime shouldBe LocalTime.of(10, 0)
            updated.workTime.endTime shouldBe LocalTime.of(19, 0)
        }

        @Tag("TC-SCH-002-04")
        "근무 날짜 변경" {
            val schedule = createSchedule()
            val updated = schedule.updateTime(
                context,
                workDate = WorkDate(LocalDate.of(2026, 3, 11)),
                workTime = null
            )
            updated.workDate.value shouldBe LocalDate.of(2026, 3, 11)
        }
    })
