package io.github.andreipiatrou.sut.book;

import io.github.andreipiatrou.sut.common.ConflictException;
import io.github.andreipiatrou.sut.common.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public BookResponse create(BookRequest req) {
        repository.findByIsbn(req.isbn()).ifPresent(existing -> {
            throw new ConflictException("Book with isbn=" + req.isbn() + " already exists");
        });
        Book saved = repository.save(new Book(req.title(), req.author(), req.isbn(), req.totalCopies()));
        return BookResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public BookResponse get(Long id) {
        return BookResponse.from(loadOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> search(String title, String author, Pageable pageable) {
        return repository.search(title, author, pageable).map(BookResponse::from);
    }

    public BookResponse update(Long id, BookRequest req) {
        Book book = loadOrThrow(id);
        repository.findByIsbn(req.isbn())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ConflictException("Another book already uses isbn=" + req.isbn());
                });
        book.setTitle(req.title());
        book.setAuthor(req.author());
        book.setIsbn(req.isbn());
        book.setTotalCopies(req.totalCopies());
        return BookResponse.from(book);
    }

    public void delete(Long id) {
        Book book = loadOrThrow(id);
        if (book.getAvailableCopies() != book.getTotalCopies()) {
            throw new ConflictException("Cannot delete book with active loans");
        }
        repository.delete(book);
    }

    Book loadOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Book id=" + id + " not found"));
    }
}
