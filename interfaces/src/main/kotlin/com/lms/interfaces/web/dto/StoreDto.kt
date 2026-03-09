package com.lms.interfaces.web.dto

import com.lms.application.store.StoreResult
import jakarta.validation.constraints.NotBlank
import java.time.Instant

data class CreateStoreRequest(
    @field:NotBlank(message = "매장명은 필수입니다")
    val name: String,
    @field:NotBlank(message = "위치는 필수입니다")
    val location: String
)

data class UpdateStoreRequest(val name: String?, val location: String?)

data class StoreResponse(val id: String, val name: String, val location: String, val createdAt: Instant) {
    companion object {
        fun from(result: StoreResult) = StoreResponse(
            id = result.id,
            name = result.name,
            location = result.location,
            createdAt = result.createdAt
        )
    }
}
