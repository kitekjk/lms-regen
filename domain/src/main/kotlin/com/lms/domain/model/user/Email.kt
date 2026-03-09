package com.lms.domain.model.user

data class Email(val value: String) {
    init {
        require(EMAIL_PATTERN.matches(value)) {
            "올바른 이메일 형식이 아닙니다: $value"
        }
    }

    companion object {
        private val EMAIL_PATTERN = Regex(
            "^[a-zA-Z0-9.!#\$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?" +
                "(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*\$"
        )
    }
}
