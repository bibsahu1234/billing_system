package com.electricity.bill_system.billing.exception

class UserNotFoundException(userId: Long) :
    RuntimeException("User not found with id: $userId")