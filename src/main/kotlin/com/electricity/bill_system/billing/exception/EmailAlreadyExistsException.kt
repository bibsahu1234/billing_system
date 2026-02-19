package com.electricity.bill_system.billing.exception

class EmailAlreadyExistsException(email: String) :
    RuntimeException("Email '$email' is already registered")