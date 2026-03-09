package com.lms.application.store

import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.StoreException
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.store.StoreRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class GetStoreCommand(val storeId: String?)

@Service
@Transactional(readOnly = true)
class GetStoreAppService(private val storeRepository: StoreRepository) {
    fun execute(command: GetStoreCommand): List<StoreResult> = if (command.storeId != null) {
        val store = storeRepository.findById(StoreId(command.storeId))
            ?: throw StoreException(ErrorCode.STORE001)
        listOf(StoreResult.from(store))
    } else {
        storeRepository.findAll().map { StoreResult.from(it) }
    }
}
