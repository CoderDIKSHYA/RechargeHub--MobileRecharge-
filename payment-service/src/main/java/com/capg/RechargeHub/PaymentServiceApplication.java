/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : PaymentServiceApplication
 * DESCRIPTION:
 *   Entry point for the Payment Service microservice.
 *   Bootstraps the Spring Boot application with JPA, RabbitMQ AMQP,
 *   and Eureka client auto-configuration.
 *   Processes payment transactions and publishes events to RabbitMQ.
 * ================================================================ */
package com.capg.RechargeHub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PaymentServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PaymentServiceApplication.class, args);
		System.out.println("Payment service server started");
	}

}
