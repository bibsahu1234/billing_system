package com.electricity.bill_system.billing.exception

class DuplicateUniqueServiceNumberException(uniqueServiceNumber: String) :
    RuntimeException("Bill with Unique Service Number $uniqueServiceNumber already exists")