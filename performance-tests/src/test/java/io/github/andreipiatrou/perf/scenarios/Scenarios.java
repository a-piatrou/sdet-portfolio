package io.github.andreipiatrou.perf.scenarios;

import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.feed;
import static io.gatling.javaapi.core.CoreDsl.jsonPath;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.github.andreipiatrou.perf.feeders.Feeders;
import java.time.Duration;

public final class Scenarios {

    private Scenarios() {}

    public static ChainBuilder searchBooks() {
        return feed(Feeders.bookSearch())
                .exec(http("Search books")
                        .get("/api/v1/books?title=#{title}&author=#{author}&page=0&size=20")
                        .check(status().is(200)));
    }

    public static ChainBuilder getBookById() {
        return feed(Feeders.seededBookIds())
                .exec(http("Get book by id")
                        .get("/api/v1/books/#{bookId}")
                        .check(status().is(200)));
    }

    public static ChainBuilder createBook() {
        return feed(Feeders.uniqueBookPayload())
                .exec(http("Create book")
                        .post("/api/v1/books")
                        .body(StringBody(
                                """
                                {
                                  "title": "#{title}",
                                  "author": "#{author}",
                                  "isbn": "#{isbn}",
                                  "totalCopies": #{totalCopies}
                                }
                                """))
                        .check(status().is(201))
                        .check(jsonPath("$.id").saveAs("createdBookId")));
    }

    public static ChainBuilder createThenFetch() {
        return exec(createBook())
                .pause(Duration.ofMillis(50))
                .exec(http("Read just-created book")
                        .get("/api/v1/books/#{createdBookId}")
                        .check(status().is(200)));
    }

    public static ScenarioBuilder readHeavyBrowse() {
        return scenario("ReadHeavyBrowse")
                .exec(searchBooks())
                .pause(Duration.ofMillis(100))
                .exec(getBookById())
                .pause(Duration.ofMillis(100))
                .exec(getBookById())
                .pause(Duration.ofMillis(100))
                .exec(searchBooks())
                .pause(Duration.ofMillis(200))
                .exec(createBook());
    }

    public static ScenarioBuilder writeOnlyCatalogAdmin() {
        return scenario("WriteOnlyCatalogAdmin").exec(createThenFetch()).pause(Duration.ofMillis(250));
    }
}
