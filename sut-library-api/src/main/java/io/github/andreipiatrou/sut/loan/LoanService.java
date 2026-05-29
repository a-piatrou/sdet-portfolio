package io.github.andreipiatrou.sut.loan;

import io.github.andreipiatrou.sut.book.Book;
import io.github.andreipiatrou.sut.book.BookService;
import io.github.andreipiatrou.sut.common.ConflictException;
import io.github.andreipiatrou.sut.common.NotFoundException;
import io.github.andreipiatrou.sut.member.MemberService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneOffset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LoanService {

    public static final Period DEFAULT_LOAN_PERIOD = Period.ofDays(14);

    private final LoanRepository repository;
    private final BookService bookService;
    private final MemberService memberService;
    private final Clock clock;

    public LoanService(LoanRepository repository, BookService bookService, MemberService memberService, Clock clock) {
        this.repository = repository;
        this.bookService = bookService;
        this.memberService = memberService;
        this.clock = clock;
    }

    public LoanResponse borrow(LoanRequest req) {
        memberService.loadOrThrow(req.memberId());
        Book book = bookService.loadOrThrow(req.bookId());
        if (book.getAvailableCopies() <= 0) {
            throw new ConflictException("No copies available for book id=" + book.getId());
        }
        book.borrowOne();
        Instant now = Instant.now(clock);
        LocalDate due = LocalDate.ofInstant(now, ZoneOffset.UTC).plus(DEFAULT_LOAN_PERIOD);
        return LoanResponse.from(repository.save(new Loan(book.getId(), req.memberId(), now, due)));
    }

    public LoanResponse returnLoan(Long loanId) {
        Loan loan = repository.findById(loanId)
                .orElseThrow(() -> new NotFoundException("Loan id=" + loanId + " not found"));
        if (!loan.isActive()) {
            throw new ConflictException("Loan id=" + loanId + " is already returned");
        }
        Book book = bookService.loadOrThrow(loan.getBookId());
        book.returnOne();
        loan.markReturned(Instant.now(clock));
        return LoanResponse.from(loan);
    }

    @Transactional(readOnly = true)
    public Page<LoanResponse> list(boolean activeOnly, Pageable pageable) {
        Page<Loan> page = activeOnly
                ? repository.findAllByReturnedAtIsNull(pageable)
                : repository.findAll(pageable);
        return page.map(LoanResponse::from);
    }
}
