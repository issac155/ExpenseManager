package com.expensemanager.auth.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("/api")
public class HealthController {

    @GetMapping("/health")
    public String checkHealth() {
        return "Auth Service is Running ";
    }

}
