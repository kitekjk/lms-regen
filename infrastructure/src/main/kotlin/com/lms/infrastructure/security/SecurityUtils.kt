package com.lms.infrastructure.security

import com.lms.domain.model.user.Role
import org.springframework.security.core.context.SecurityContextHolder

object SecurityUtils {

    fun getCurrentUserId(): String = SecurityContextHolder.getContext().authentication?.principal as? String
        ?: throw IllegalStateException("인증 정보를 찾을 수 없습니다")

    fun getCurrentUserRole(): Role {
        val authority = SecurityContextHolder.getContext().authentication?.authorities?.firstOrNull()
            ?: throw IllegalStateException("권한 정보를 찾을 수 없습니다")
        val roleName = authority.authority.removePrefix("ROLE_")
        return Role.valueOf(roleName)
    }

    fun getCurrentUserStoreId(): String? = SecurityContextHolder.getContext().authentication?.credentials as? String

    fun isSuperAdmin(): Boolean = getCurrentUserRole() == Role.SUPER_ADMIN

    fun isManager(): Boolean = getCurrentUserRole() == Role.MANAGER

    fun belongsToStore(storeId: String): Boolean {
        if (isSuperAdmin()) return true
        return getCurrentUserStoreId() == storeId
    }

    fun isCurrentUser(userId: String): Boolean = getCurrentUserId() == userId
}
