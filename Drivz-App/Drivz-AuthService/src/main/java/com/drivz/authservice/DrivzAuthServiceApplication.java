package com.drivz.authservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaAuditing
@EnableJpaRepositories
@EntityScan("com.drivz.commonLibrary")
public class DrivzAuthServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(DrivzAuthServiceApplication.class, args);
	}

}
