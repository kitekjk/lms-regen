package com.lms.interfaces.web.controller

import com.lms.application.store.CreateStoreAppService
import com.lms.application.store.DeleteStoreAppService
import com.lms.application.store.GetStoreAppService
import com.lms.application.store.StoreResult
import com.lms.application.store.UpdateStoreAppService
import com.lms.infrastructure.security.JwtTokenProvider
import com.lms.infrastructure.security.SecurityUtils
import com.ninjasquad.springmockk.MockkBean
import io.kotest.core.spec.style.StringSpec
import io.kotest.extensions.spring.SpringExtension
import io.mockk.every
import io.mockk.mockkObject
import org.junit.jupiter.api.Tag
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant

@WebMvcTest(StoreController::class)
@Tag("Integration")
class StoreControllerTest : StringSpec() {

    override fun extensions() = listOf(SpringExtension)

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var jwtTokenProvider: JwtTokenProvider

    @MockkBean
    lateinit var createStoreAppService: CreateStoreAppService

    @MockkBean
    lateinit var getStoreAppService: GetStoreAppService

    @MockkBean
    lateinit var updateStoreAppService: UpdateStoreAppService

    @MockkBean
    lateinit var deleteStoreAppService: DeleteStoreAppService

    init {
        val now = Instant.parse("2026-01-01T00:00:00Z")

        "TC-STORE-001-05: SUPER_ADMIN 매장 생성 성공" {
            every { createStoreAppService.execute(any()) } returns StoreResult(
                id = "store-001",
                name = "강남점",
                location = "서울시 강남구",
                createdAt = now,
            )

            mockMvc.perform(
                post("/api/stores")
                    .with(csrf())
                    .with(user("admin-user").roles("SUPER_ADMIN"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "name": "강남점",
                            "location": "서울시 강남구"
                        }
                        """.trimIndent(),
                    ),
            )
                .andExpect(status().isCreated)
                .andExpect(jsonPath("$.id").value("store-001"))
                .andExpect(jsonPath("$.name").value("강남점"))
                .andExpect(jsonPath("$.location").value("서울시 강남구"))
        }

        "TC-STORE-002-05: 매장 목록 조회 성공" {
            every { getStoreAppService.execute(any()) } returns listOf(
                StoreResult(id = "store-001", name = "강남점", location = "서울시 강남구", createdAt = now),
                StoreResult(id = "store-002", name = "홍대점", location = "서울시 마포구", createdAt = now),
            )

            mockMvc.perform(
                get("/api/stores")
                    .with(user("manager-user").roles("MANAGER")),
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("store-001"))
                .andExpect(jsonPath("$[0].name").value("강남점"))
                .andExpect(jsonPath("$[1].id").value("store-002"))
                .andExpect(jsonPath("$[1].name").value("홍대점"))
        }

        "TC-STORE-003-05: SUPER_ADMIN 매장 수정 성공" {
            mockkObject(SecurityUtils)
            every { SecurityUtils.getCurrentUserId() } returns "admin-user"
            every { updateStoreAppService.execute(any(), any()) } returns StoreResult(
                id = "store-001",
                name = "강남2호점",
                location = "서울시 강남구 역삼동",
                createdAt = now,
            )

            mockMvc.perform(
                put("/api/stores/store-001")
                    .with(csrf())
                    .with(user("admin-user").roles("SUPER_ADMIN"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "name": "강남2호점",
                            "location": "서울시 강남구 역삼동"
                        }
                        """.trimIndent(),
                    ),
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.id").value("store-001"))
                .andExpect(jsonPath("$.name").value("강남2호점"))
                .andExpect(jsonPath("$.location").value("서울시 강남구 역삼동"))
        }

        "TC-STORE-004-06: SUPER_ADMIN 매장 삭제 성공" {
            every { deleteStoreAppService.execute(any()) } returns Unit

            mockMvc.perform(
                delete("/api/stores/store-001")
                    .with(csrf())
                    .with(user("admin-user").roles("SUPER_ADMIN")),
            )
                .andExpect(status().isNoContent)
        }
    }
}
