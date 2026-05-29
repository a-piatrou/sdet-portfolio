package io.github.andreipiatrou.sut.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.andreipiatrou.sut.book.Book;
import io.github.andreipiatrou.sut.book.BookService;
import io.github.andreipiatrou.sut.common.ConflictException;
import io.github.andreipiatrou.sut.member.Member;
import io.github.andreipiatrou.sut.member.MemberService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class LoanServiceTest {

    private final LoanRepository loanRepository = mock(LoanRepository.class);
    private final BookService bookService = mock(BookService.class);
    private final MemberService memberService = mock(MemberService.class);
    private final Clock fixedClock = Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
    private final LoanService service = new LoanService(loanRepository, bookService, memberService, fixedClock);

    @Test
    void borrow_succeeds_andDecrementsAvailable() {
        Book book = new Book("T", "A", "9781234567890", 2);
        ReflectionTestUtils.setField(book, "id", 1L);
        Member member = new Member("M", "m@e.com");
        ReflectionTestUtils.setField(member, "id", 10L);
        when(bookService.loadOrThrow(1L)).thenReturn(book);
        when(memberService.loadOrThrow(10L)).thenReturn(member);
        when(loanRepository.save(any())).thenAnswer(inv -> {
            Loan l = inv.getArgument(0);
            ReflectionTestUtils.setField(l, "id", 555L);
            return l;
        });

        LoanResponse resp = service.borrow(new LoanRequest(1L, 10L));

        assertThat(resp.id()).isEqualTo(555L);
        assertThat(book.getAvailableCopies()).isEqualTo(1);
        assertThat(resp.active()).isTrue();
        assertThat(resp.dueDate()).isEqualTo("2026-01-15");
    }

    @Test
    void borrow_throwsConflict_whenNoCopiesAvailable() {
        Book book = new Book("T", "A", "9781234567890", 1);
        ReflectionTestUtils.setField(book, "id", 1L);
        book.borrowOne();
        Member member = new Member("M", "m@e.com");
        ReflectionTestUtils.setField(member, "id", 10L);
        when(memberService.loadOrThrow(10L)).thenReturn(member);
        when(bookService.loadOrThrow(1L)).thenReturn(book);

        assertThatThrownBy(() -> service.borrow(new LoanRequest(1L, 10L)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("No copies available");
    }
}
