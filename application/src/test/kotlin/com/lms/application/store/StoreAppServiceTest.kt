package com.lms.application.store

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.StoreException
import com.lms.domain.model.store.Store
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.store.StoreLocation
import com.lms.domain.model.store.StoreName
import com.lms.domain.model.store.StoreRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Tag
import java.time.Instant

@Tag("TC-STORE")
class StoreAppServiceTest :
    StringSpec({

        val storeRepository = mockk<StoreRepository>()

        val createService = CreateStoreAppService(storeRepository)
        val updateService = UpdateStoreAppService(storeRepository)
        val deleteService = DeleteStoreAppService(storeRepository)
        val getService = GetStoreAppService(storeRepository)

        val storeId = StoreId("store-001")
        val now = Instant.now()
        val context = DomainContext(userId = "user-001", userName = "관리자", requestedAt = now)

        val existingStore = Store.reconstruct(
            id = storeId,
            name = StoreName("강남점"),
            location = StoreLocation("서울시 강남구"),
            createdAt = now
        )

        @Tag("TC-STORE-001-01")
        "매장 등록 성공" {
            every { storeRepository.findByName(StoreName("강남점")) } returns null
            every { storeRepository.save(any()) } answers { firstArg() }

            val result = createService.execute(
                CreateStoreCommand(name = "강남점", location = "서울시 강남구")
            )

            result.name shouldBe "강남점"
            result.location shouldBe "서울시 강남구"

            verify { storeRepository.save(any()) }
        }

        @Tag("TC-STORE-001-02")
        "중복 매장명 등록 실패" {
            every { storeRepository.findByName(StoreName("강남점")) } returns existingStore

            val exception = shouldThrow<StoreException> {
                createService.execute(
                    CreateStoreCommand(name = "강남점", location = "서울시 강남구 다른 위치")
                )
            }
            exception.errorCode shouldBe ErrorCode.STORE002
        }

        @Tag("TC-STORE-002-01")
        "매장 수정 성공" {
            every { storeRepository.findById(storeId) } returns existingStore
            every { storeRepository.save(any()) } answers { firstArg() }

            val result = updateService.execute(
                UpdateStoreCommand(storeId = storeId.value, name = "서초점", location = "서울시 서초구"),
                context
            )

            result.name shouldBe "서초점"
            result.location shouldBe "서울시 서초구"

            verify { storeRepository.save(any()) }
        }

        @Tag("TC-STORE-002-02")
        "존재하지 않는 매장 수정 실패" {
            every { storeRepository.findById(StoreId("non-existent")) } returns null

            val exception = shouldThrow<StoreException> {
                updateService.execute(
                    UpdateStoreCommand(storeId = "non-existent", name = "새이름", location = null),
                    context
                )
            }
            exception.errorCode shouldBe ErrorCode.STORE001
        }

        @Tag("TC-STORE-003-01")
        "매장 삭제 성공" {
            every { storeRepository.findById(storeId) } returns existingStore
            justRun { storeRepository.delete(existingStore) }

            deleteService.execute(DeleteStoreCommand(storeId = storeId.value))

            verify { storeRepository.delete(existingStore) }
        }

        @Tag("TC-STORE-004-01")
        "매장 조회 성공" {
            every { storeRepository.findById(storeId) } returns existingStore

            val result = getService.execute(GetStoreCommand(storeId = storeId.value))

            result.size shouldBe 1
            result[0].id shouldBe storeId.value
            result[0].name shouldBe "강남점"
        }
    })
