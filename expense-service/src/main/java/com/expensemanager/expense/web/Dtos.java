package com.expensemanager.expense.web;

import jakarta.validation.constraints.*;

public final class Dtos {

    private Dtos() {

    }

    public record CategoryRequest(
            @NotBlank(message = "Enter a name")
            @Size(max = 60)
            String name,
            @Pattern(regexp = "(?i)expense|income",
                    message = "Kind must be expense or income.")
            String kind,
            @Size(max = 40)
            String icon) {

    }

    public record CategoryResponse(
            Long id,
            String name,
            String kind,
            String icon) {

    }

}
