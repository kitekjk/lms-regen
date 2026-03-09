package com.lms.infrastructure.persistence.impl

import com.lms.domain.model.user.Email
import com.lms.domain.model.user.User
import com.lms.domain.model.user.UserId
import com.lms.domain.model.user.UserRepository
import com.lms.infrastructure.persistence.entity.JpaUser
import com.lms.infrastructure.persistence.repository.SpringDataUserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class UserRepositoryImpl(private val springDataUserRepository: SpringDataUserRepository,) : UserRepository {

    override fun findById(id: UserId): User? = springDataUserRepository.findByIdOrNull(id.value)?.toDomain()

    override fun findByEmail(email: Email): User? = springDataUserRepository.findByEmail(email.value)?.toDomain()

    override fun existsByEmail(email: Email): Boolean = springDataUserRepository.existsByEmail(email.value)

    override fun save(user: User): User = springDataUserRepository.save(JpaUser.fromDomain(user)).toDomain()
}
