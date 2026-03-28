/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : UserServiceApplication
 * DESCRIPTION:
 *   Entry point for the User Service microservice.
 *   Bootstraps the Spring Boot application with security,
 *   JPA, and Eureka client auto-configuration.
 *   Handles user registration, login (JWT), and profile retrieval.
 * ================================================================ */
package com.capg.RechargeHub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UserServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
		System.out.println("User service server started");
	}
}
