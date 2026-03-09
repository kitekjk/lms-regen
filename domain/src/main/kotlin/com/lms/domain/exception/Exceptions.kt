package com.lms.domain.exception

class AuthException(errorCode: ErrorCode, message: String = errorCode.description) : DomainException(errorCode, message)

class RegistrationException(errorCode: ErrorCode, message: String = errorCode.description) :
    DomainException(errorCode, message)

class EmployeeException(errorCode: ErrorCode, message: String = errorCode.description) :
    DomainException(errorCode, message)

class StoreException(errorCode: ErrorCode, message: String = errorCode.description) :
    DomainException(errorCode, message)

class AttendanceException(errorCode: ErrorCode, message: String = errorCode.description) :
    DomainException(errorCode, message)

class WorkScheduleException(errorCode: ErrorCode, message: String = errorCode.description) :
    DomainException(errorCode, message)

class LeaveException(errorCode: ErrorCode, message: String = errorCode.description) :
    DomainException(errorCode, message)

class PayrollException(errorCode: ErrorCode, message: String = errorCode.description) :
    DomainException(errorCode, message)

class PayrollPolicyException(errorCode: ErrorCode, message: String = errorCode.description) :
    DomainException(errorCode, message)
