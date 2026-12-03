package com.example.hms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Hospital Management System Spring Boot application.
 *
 * @author Deepanwitha
 */
@SpringBootApplication
public class HospitalManagementSystemApplication {

	/**
	 * Bootstraps the Spring application context and starts the embedded web server.
	 *
	 * @param applicationArgs command-line arguments passed at startup
	 */
	public static void main(String[] applicationArgs) {
		SpringApplication.run(HospitalManagementSystemApplication.class, applicationArgs);
	}
}
