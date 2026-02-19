package com.electricity.bill_system.billing.exception

class UsernameAlreadyExistsException(username: String) :
    RuntimeException("Username '$username' is already taken")