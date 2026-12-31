package com.example.book_catalog_service.bookcatalog;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AddBookInput(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 120) String authorName,
        @NotNull @Min(0) @Max(2100) Integer publishedYear
) {
}
