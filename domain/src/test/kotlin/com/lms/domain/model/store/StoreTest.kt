package com.lms.domain.model.store

import com.lms.domain.common.DomainContext
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.Tag
import java.time.Instant

@Tag("TC-STORE")
class StoreTest :
    StringSpec({
        val context = DomainContext(userId = "admin", userName = "관리자", requestedAt = Instant.now())

        @Tag("TC-STORE-001-01")
        "매장 생성 성공" {
            val store = Store.create(StoreName("강남점"), StoreLocation("서울시 강남구"), Instant.now())
            store.id.value shouldNotBe ""
            store.name.value shouldBe "강남점"
            store.location.value shouldBe "서울시 강남구"
        }

        @Tag("TC-STORE-002-01")
        "매장 이름과 위치 수정 성공" {
            val store = Store.create(StoreName("강남점"), StoreLocation("서울시 강남구"), Instant.now())
            val updated = store.updateName(context, StoreName("강남역점"))
                .updateLocation(context, StoreLocation("서울시 강남구 역삼로 100"))
            updated.name.value shouldBe "강남역점"
            updated.location.value shouldBe "서울시 강남구 역삼로 100"
            updated.id shouldBe store.id
        }
    })
