package com.lms.domain.exception

open class DomainException(val errorCode: ErrorCode, override val message: String = errorCode.description) :
    RuntimeException(message)
