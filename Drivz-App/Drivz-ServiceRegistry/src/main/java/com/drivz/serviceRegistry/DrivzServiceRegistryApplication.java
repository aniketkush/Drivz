package com.drivz.serviceRegistry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class DrivzServiceRegistryApplication {

	public static void main(String[] args) {
		SpringApplication.run(DrivzServiceRegistryApplication.class, args);
	}

}
