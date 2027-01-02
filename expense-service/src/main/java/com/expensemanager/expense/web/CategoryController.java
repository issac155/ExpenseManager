package com.expensemanager.expense.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.expensemanager.expense.service.CategoryService;
import com.expensemanager.expense.web.Dtos.CategoryRequest;
import com.expensemanager.expense.web.Dtos.CategoryResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    public final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;

    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@RequestAttribute("userId") Long userId,
            @Valid @RequestBody CategoryRequest body
    ) {
        System.out.println("dsdsd");
        return service.createCategory(userId, body);

    }

    @GetMapping
    public List<CategoryResponse> list(@RequestAttribute("userId") Long userId, @RequestParam(required = false) String kind) {
        return service.getAllCategories(userId, kind);
    }

}
