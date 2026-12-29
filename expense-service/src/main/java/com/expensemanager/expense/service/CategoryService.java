package com.expensemanager.expense.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.expensemanager.expense.entity.Category;
import com.expensemanager.expense.entity.Kind;
import com.expensemanager.expense.repository.CategoryRepository;

@Service
public class CategoryService {

    public record Seed(String name, Kind kind, String icon) {

    }

    public static final List<Seed> DEFAULTS = List.of(
            new Seed("Food & Dining", Kind.EXPENSE, "restaurant"),
            new Seed("Transport", Kind.EXPENSE, "directions_car"),
            new Seed("Shopping", Kind.EXPENSE, "shopping_bag"),
            new Seed("Bills & Utilities", Kind.EXPENSE, "receipt_long"),
            new Seed("Entertainment", Kind.EXPENSE, "movie"),
            new Seed("Health", Kind.EXPENSE, "favorite"),
            new Seed("Other", Kind.EXPENSE, "more_horiz"),
            new Seed("Salary", Kind.INCOME, "payments"),
            new Seed("Freelance", Kind.INCOME, "work"),
            new Seed("Other Income", Kind.INCOME, "savings")
    );

    public final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories(Long userId) {
        return categoryRepository.findAllByUserIdOrderByNameAsc(userId);
    }

    public Category createCategory(
            Long userId,
            String name,
            Kind kind,
            String icon
    ) {
        boolean exists = categoryRepository
                .existsByUserIdAndNameIgnoreCaseAndKind(userId, name, kind);

        if (exists) {
            throw new RuntimeException("Category already exists");

        }
        Category category = new Category(userId, name, kind, icon);
        return categoryRepository.save(category);

    }

}
