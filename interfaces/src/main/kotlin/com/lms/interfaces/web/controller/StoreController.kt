package com.lms.interfaces.web.controller

import com.lms.application.store.*
import com.lms.domain.common.DomainContext
import com.lms.infrastructure.security.SecurityUtils
import com.lms.interfaces.web.dto.*
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.time.Instant

@RestController
@RequestMapping("/api/stores")
class StoreController(
    private val createStoreAppService: CreateStoreAppService,
    private val getStoreAppService: GetStoreAppService,
    private val updateStoreAppService: UpdateStoreAppService,
    private val deleteStoreAppService: DeleteStoreAppService
) {
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    fun create(@Valid @RequestBody request: CreateStoreRequest): ResponseEntity<StoreResponse> {
        val result = createStoreAppService.execute(CreateStoreCommand(request.name, request.location))
        return ResponseEntity.status(HttpStatus.CREATED).body(StoreResponse.from(result))
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun list(): ResponseEntity<List<StoreResponse>> {
        val result = getStoreAppService.execute(GetStoreCommand(storeId = null))
        return ResponseEntity.ok(result.map { StoreResponse.from(it) })
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MANAGER')")
    fun getById(@PathVariable id: String): ResponseEntity<StoreResponse> {
        val result = getStoreAppService.execute(GetStoreCommand(storeId = id))
        return ResponseEntity.ok(StoreResponse.from(result.first()))
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    fun update(
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateStoreRequest
    ): ResponseEntity<StoreResponse> {
        val context = DomainContext(
            userId = SecurityUtils.getCurrentUserId(),
            userName = "",
            requestedAt = Instant.now()
        )
        val result = updateStoreAppService.execute(UpdateStoreCommand(id, request.name, request.location), context)
        return ResponseEntity.ok(StoreResponse.from(result))
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    fun delete(@PathVariable id: String): ResponseEntity<Void> {
        deleteStoreAppService.execute(DeleteStoreCommand(id))
        return ResponseEntity.noContent().build()
    }
}
