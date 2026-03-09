package com.lms.infrastructure.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@Configuration
@EnableJpaRepositories(basePackages = ["com.lms.infrastructure.persistence.repository"])
@EnableConfigurationProperties(JwtProperties::class)
class JpaConfig
