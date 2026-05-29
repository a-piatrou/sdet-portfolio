package io.github.andreipiatrou.sut.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.andreipiatrou.sut.common.ConflictException;
import io.github.andreipiatrou.sut.common.NotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class BookServiceTest {

    private final BookRepository repository = mock(BookRepository.class);
    private final BookService service = new BookService(repository);

    @Test
    void create_persistsBook_whenIsbnUnique() {
        BookRequest req = new BookRequest("Test", "Author", "9781234567890", 3);
        when(repository.findByIsbn(req.isbn())).thenReturn(Optional.empty());
        when(repository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            ReflectionTestUtils.setField(b, "id", 42L);
            return b;
        });

        BookResponse out = service.create(req);

        assertThat(out.id()).isEqualTo(42L);
        assertThat(out.availableCopies()).isEqualTo(3);
    }

    @Test
    void create_throwsConflict_whenIsbnAlreadyUsed() {
        BookRequest req = new BookRequest("Test", "Author", "9781234567890", 3);
        when(repository.findByIsbn(req.isbn())).thenReturn(Optional.of(new Book("X", "Y", req.isbn(), 1)));

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining(req.isbn());
    }

    @Test
    void get_throwsNotFound_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");
    }
}
