package io.github.andreipiatrou.sut.config;

import io.github.andreipiatrou.sut.book.Book;
import io.github.andreipiatrou.sut.book.BookRepository;
import io.github.andreipiatrou.sut.member.Member;
import io.github.andreipiatrou.sut.member.MemberRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class DataSeeder {

    @Bean
    CommandLineRunner seed(BookRepository books, MemberRepository members) {
        return args -> {
            if (books.count() == 0) {
                books.saveAll(List.of(
                        new Book("Effective Java", "Joshua Bloch", "9780134685991", 5),
                        new Book("Java Concurrency in Practice", "Brian Goetz", "9780321349606", 3),
                        new Book("Clean Code", "Robert C. Martin", "9780132350884", 4),
                        new Book("The Pragmatic Programmer", "Andrew Hunt", "9780135957059", 2),
                        new Book("Designing Data-Intensive Applications", "Martin Kleppmann", "9781449373320", 6),
                        new Book("Refactoring", "Martin Fowler", "9780134757599", 3),
                        new Book("Domain-Driven Design", "Eric Evans", "9780321125217", 2),
                        new Book("Continuous Delivery", "Jez Humble", "9780321601919", 3)));
            }
            if (members.count() == 0) {
                members.saveAll(List.of(
                        new Member("Alice Johnson", "alice@example.com"),
                        new Member("Bob Smith", "bob@example.com"),
                        new Member("Carol Davis", "carol@example.com"),
                        new Member("Dave Wilson", "dave@example.com")));
            }
        };
    }
}
