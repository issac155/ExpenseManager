package com.expensemanager.expense.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.expensemanager.expense.common.FieldException;
import com.expensemanager.expense.entity.Category;
import com.expensemanager.expense.entity.Kind;
import com.expensemanager.expense.repository.CategoryRepository;
import com.expensemanager.expense.web.Dtos.CategoryRequest;
import com.expensemanager.expense.web.Dtos.CategoryResponse;

import jakarta.transaction.Transactional;

@Service
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);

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
        seedIfEmpty(userId);
        return categoryRepository.findAllByUserIdOrderByNameAsc(userId);
    }

    public List<CategoryResponse> getAllCategories(Long userId, String kind) {
        seedIfEmpty(userId);
        List<Category> found = (kind == null || kind.isBlank())
                ? categoryRepository.findByUserIdOrderByNameAsc(userId)
                : categoryRepository.findByUserIdAndKindOrderByNameAsc(userId, parseKind(kind));
        return found.stream().map(CategoryService::toResponse).toList();
    }

    public static String iconOrDefault(String icon) {
        return icon == null || icon.isBlank()
                ? "label" : icon.trim();
    }

    static CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getKind().json(), c.getIcon());
    }

    private void seedIfEmpty(long userId) {
        if (categoryRepository.countByUserId(userId) > 0) {
            return;
        }
        try {
            categoryRepository.saveAll(DEFAULTS.stream()
                    .map(s -> new Category(userId, s.name(), s.kind(), s.icon()))
                    .toList());
        } catch (DataIntegrityViolationException e) {
            if (categoryRepository.findAllByUserIdOrderByNameAsc(userId).isEmpty()) {
                throw e;
            }
            log.warn("Default categories were seeded concurrently for user {}", userId);
        }
    }

    @Transactional
    public CategoryResponse createCategory(
            Long userId, CategoryRequest r
    ) {
        System.out.println("Received name: " + r.name());

        String name = r.name().trim();
        Kind kind = parseKind(r.kind());

        if (categoryRepository.existsByUserIdAndNameIgnoreCaseAndKind(userId, name, kind)) {
            throw new FieldException("name", "You already have this category.");
        }

        return toResponse(categoryRepository.save(
                new Category(userId, name, kind, iconOrDefault(r.icon()))
        ));

    }

    public static Kind parseKind(String kind) {
        try {
            return Kind.parse(kind);
        } catch (IllegalArgumentException e) {
            throw new FieldException("kind", "Kind must be expense or income.");
        }
    }

}
