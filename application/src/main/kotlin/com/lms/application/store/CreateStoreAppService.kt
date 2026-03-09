package com.lms.application.store

import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.StoreException
import com.lms.domain.model.store.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

data class CreateStoreCommand(val name: String, val location: String)

data class StoreResult(val id: String, val name: String, val location: String, val createdAt: Instant) {
    companion object {
        fun from(store: Store): StoreResult = StoreResult(
            id = store.id.value,
            name = store.name.value,
            location = store.location.value,
            createdAt = store.createdAt
        )
    }
}

@Service
@Transactional
class CreateStoreAppService(private val storeRepository: StoreRepository) {
    fun execute(command: CreateStoreCommand): StoreResult {
        if (storeRepository.findByName(StoreName(command.name)) != null) {
            throw StoreException(ErrorCode.STORE002)
        }

        val store = Store.create(
            name = StoreName(command.name),
            location = StoreLocation(command.location),
            createdAt = Instant.now()
        )

        return StoreResult.from(storeRepository.save(store))
    }
}
