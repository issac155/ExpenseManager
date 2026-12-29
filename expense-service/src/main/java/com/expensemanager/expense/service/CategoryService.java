package com.expensemanager.expense.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.expensemanager.expense.repository.CategoryRepository;

@Service
public class CategoryService {

    public final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category>getAllCategories(Long userId){
        return categoryRepository.findAllByUserIdOrderByNameAsc(userId);
    }

    public Category createCategory(
         Long userId,
            String name,
            Kind kind,
            String icon
    ){
        boolean exists=categoryRepository
        .existsByUserIdAndIgnoreCaseAndKind(userId, name, kind);

        if(exists){
            throw new RuntimeException("Category already exists");

        }
        Category category =new Category(userId, name, kind, icon);
        return categoryRepository.save(category);

    }


}
