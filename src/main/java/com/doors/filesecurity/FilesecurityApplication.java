package com.doors.filesecurity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class FilesecurityApplication {

	public static void main(String[] args) {
		SpringApplication.run(FilesecurityApplication.class, args);
		System.out.println("\n==============================================");
		System.out.println("File Security Application Started Successfully!");
		System.out.println("Access the application at: http://localhost:8080");
		System.out.println("==============================================");
		System.out.println("Default Users:");
		System.out.println("  Admin: username=admin, password=admin123");
		System.out.println("  User:  username=user1, password=user123");
		System.out.println("==============================================\n");
	}

}
