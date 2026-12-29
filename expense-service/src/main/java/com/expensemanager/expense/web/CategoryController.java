package com.expensemanager.expense.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.expensemanager.expense.service.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    public final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;

    }

}
