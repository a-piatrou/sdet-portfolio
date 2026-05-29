package io.github.andreipiatrou.sut.loan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "loans", indexes = {
        @Index(name = "ix_loans_book", columnList = "book_id"),
        @Index(name = "ix_loans_member", columnList = "member_id"),
        @Index(name = "ix_loans_returned_at", columnList = "returned_at")
})
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "borrowed_at", nullable = false)
    private Instant borrowedAt;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "returned_at")
    private Instant returnedAt;

    protected Loan() {}

    public Loan(Long bookId, Long memberId, Instant borrowedAt, LocalDate dueDate) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowedAt = borrowedAt;
        this.dueDate = dueDate;
    }

    public void markReturned(Instant when) {
        if (returnedAt != null) {
            throw new IllegalStateException("Loan id=" + id + " already returned");
        }
        this.returnedAt = when;
    }

    public boolean isActive() {
        return returnedAt == null;
    }

    public Long getId() { return id; }
    public Long getBookId() { return bookId; }
    public Long getMemberId() { return memberId; }
    public Instant getBorrowedAt() { return borrowedAt; }
    public LocalDate getDueDate() { return dueDate; }
    public Instant getReturnedAt() { return returnedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Loan other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
