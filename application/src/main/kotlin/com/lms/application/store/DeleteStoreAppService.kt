package com.lms.application.store

import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.StoreException
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.store.StoreRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class DeleteStoreCommand(val storeId: String)

@Service
@Transactional
class DeleteStoreAppService(private val storeRepository: StoreRepository) {
    fun execute(command: DeleteStoreCommand) {
        val store = storeRepository.findById(StoreId(command.storeId))
            ?: throw StoreException(ErrorCode.STORE001)
        storeRepository.delete(store)
    }
}
