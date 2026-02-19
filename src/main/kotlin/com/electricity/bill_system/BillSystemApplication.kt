package com.electricity.bill_system

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan

@SpringBootApplication
@ComponentScan(basePackages = ["com.electricity.bill_system.*"])
class BillSystemApplication

fun main(args: Array<String>) {
	runApplication<BillSystemApplication>(*args)
}
