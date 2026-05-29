package io.github.andreipiatrou.sut.loan;

import java.time.Instant;
import java.time.LocalDate;

public record LoanResponse(
        Long id,
        Long bookId,
        Long memberId,
        Instant borrowedAt,
        LocalDate dueDate,
        Instant returnedAt,
        boolean active) {

    public static LoanResponse from(Loan l) {
        return new LoanResponse(
                l.getId(),
                l.getBookId(),
                l.getMemberId(),
                l.getBorrowedAt(),
                l.getDueDate(),
                l.getReturnedAt(),
                l.isActive());
    }
}
