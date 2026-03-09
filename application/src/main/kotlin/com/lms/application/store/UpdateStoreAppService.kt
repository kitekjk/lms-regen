package com.lms.application.store

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.StoreException
import com.lms.domain.model.store.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class UpdateStoreCommand(val storeId: String, val name: String?, val location: String?)

@Service
@Transactional
class UpdateStoreAppService(private val storeRepository: StoreRepository) {
    fun execute(command: UpdateStoreCommand, context: DomainContext): StoreResult {
        var store = storeRepository.findById(StoreId(command.storeId))
            ?: throw StoreException(ErrorCode.STORE001)

        if (command.name != null) {
            store = store.updateName(context, StoreName(command.name))
        }
        if (command.location != null) {
            store = store.updateLocation(context, StoreLocation(command.location))
        }

        return StoreResult.from(storeRepository.save(store))
    }
}
