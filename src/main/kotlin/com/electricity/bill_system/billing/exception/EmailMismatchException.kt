package com.electricity.bill_system.billing.exception

class EmailMismatchException :
    RuntimeException("Email and Confirm Email do not match")