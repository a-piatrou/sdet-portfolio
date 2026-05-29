package io.github.andreipiatrou.sut.loan;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LoanRequest(@NotNull @Positive Long bookId, @NotNull @Positive Long memberId) {}
