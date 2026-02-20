package com.drivz.ApiGateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient 
public class DrivzApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(DrivzApiGatewayApplication.class, args);
	}

}
