package com.expensemanager.expense.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.expensemanager.expense.entity.Kind;
import com.expensemanager.expense.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    interface KindTotal {

        Kind getKind();

        BigDecimal getTotal();

    }

    interface CategoryTotal {

        Long getCategoryId();

        String getName();

        BigDecimal getTotal();
    }

    interface DayTotal {

        LocalDate getDayDate();

        BigDecimal getTotal();
    }

    interface DayKindTotal {

        LocalDate getDayDate();

        Kind getKind();

        BigDecimal getTotal();
    }

    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    boolean existsByCategoryId(Long categoryId);

    @EntityGraph(attributePaths = "category")
    @Query(
            """
        select t from Transaction t 
        where t.userId=:userId
        and(:from is null or t.txDate >=:from)
        and(:to is null or t.txDate<:to)
        and(:kind is null or t.category.kind=:kind)
        and (:categoryId is null or t.category.id = :categoryId)
        and (:pattern is null or lower(t.note) like :pattern)
        """
    )




}
