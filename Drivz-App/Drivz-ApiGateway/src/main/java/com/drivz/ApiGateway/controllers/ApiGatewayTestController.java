package com.drivz.ApiGateway.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gateway")
public class ApiGatewayTestController {

    private static final Logger log = LoggerFactory.getLogger(ApiGatewayTestController.class);

    @GetMapping("/test")
    public boolean testApi(){
        log.info("test api working");
        return true;
    }
}
