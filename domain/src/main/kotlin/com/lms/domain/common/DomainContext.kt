package com.lms.domain.common

import java.time.Instant

data class DomainContext(
    val userId: String,
    val userName: String,
    val requestedAt: Instant,
    val clientIp: String? = null
)
