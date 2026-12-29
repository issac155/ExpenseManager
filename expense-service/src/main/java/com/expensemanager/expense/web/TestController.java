package com.expensemanager.expense.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/api")
    public String getCurrentUser(
            @RequestAttribute("userId") Long userId
    ) {
        return "Authenticated User ID: " + userId;

    }

}
