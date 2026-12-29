package com.expensemanager.expense.entity;

import java.util.Locale;

public enum Kind {

    EXPENSE,
    INCOME;

    public String json() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Kind parse(String s) {

        if (s == null || s.isBlank()) {
            return EXPENSE;
        }

        return valueOf(s.trim().toUpperCase(Locale.ROOT));
    }
}
