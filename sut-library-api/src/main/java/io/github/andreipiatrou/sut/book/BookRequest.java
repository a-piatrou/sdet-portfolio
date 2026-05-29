package io.github.andreipiatrou.sut.book;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 100) String author,
        @NotBlank @Pattern(regexp = "^[0-9-]{10,20}$", message = "isbn must be 10-20 digits/dashes") String isbn,
        @Min(1) int totalCopies) {}
