package com.electricity.bill_system.billing.exception

class BillNotFoundException(uniqueServiceNumber: String) :
    RuntimeException("Bill not found for Unique Service Number: $uniqueServiceNumber")