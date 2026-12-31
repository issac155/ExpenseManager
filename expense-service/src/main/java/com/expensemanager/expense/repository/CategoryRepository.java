package com.expensemanager.expense.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.expensemanager.expense.entity.Category;
import com.expensemanager.expense.entity.Kind;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByUserIdOrderByNameAsc(Long userId);

    List<Category> findByUserIdOrderByNameAsc(Long userId);

    List<Category> findByUserIdAndKindOrderByNameAsc(Long userId, Kind kind);

    long countByUserId(Long userId);

    Optional<Category> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndNameIgnoreCaseAndKind(
            Long userId,
            String name,
            Kind kind
    );

    void deleteByIdAndUserId(Long id, Long userId);

}
