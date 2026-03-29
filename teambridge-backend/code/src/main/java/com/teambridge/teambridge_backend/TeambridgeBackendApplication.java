package com.teambridge.teambridge_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.teambridge.teambridge_backend.entity")
@EnableJpaRepositories(basePackages = "com.teambridge.teambridge_backend.repository")
public class TeambridgeBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(TeambridgeBackendApplication.class, args);
	}
}