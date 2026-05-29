package io.github.andreipiatrou.sut.book;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.andreipiatrou.sut.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockitoBean BookService service;

    @Test
    void createBook_returns201_andLocationHeader() throws Exception {
        BookRequest req = new BookRequest("Effective Java", "Joshua Bloch", "9780134685991", 3);
        when(service.create(any())).thenReturn(new BookResponse(7L, req.title(), req.author(), req.isbn(), 3, 3));

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/books/7"))
                .andExpect(jsonPath("$.id", is(7)))
                .andExpect(jsonPath("$.availableCopies", is(3)));
    }

    @Test
    void createBook_returns400_whenIsbnInvalid() throws Exception {
        BookRequest req = new BookRequest("X", "Y", "bad-isbn", 1);

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.violations[?(@.field == 'isbn')]").exists());
    }

    @Test
    void getBook_returns404_whenMissing() throws Exception {
        doThrow(new NotFoundException("Book id=99 not found")).when(service).get(99L);

        mockMvc.perform(get("/api/v1/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", is("Book id=99 not found")));
    }
}
