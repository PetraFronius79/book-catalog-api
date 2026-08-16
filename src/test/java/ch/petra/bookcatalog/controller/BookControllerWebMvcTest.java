package ch.petra.bookcatalog.controller;

import ch.petra.bookcatalog.dto.BookRequest;
import ch.petra.bookcatalog.dto.BookResponse;
import ch.petra.bookcatalog.exception.BookNotFoundException;
import ch.petra.bookcatalog.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-Layer-Test: startet nur den fuer den Controller noetigen Teil des
 * Spring-Kontexts. Die Business-Logik (BookService) wird gemockt, damit
 * hier ausschliesslich HTTP-Mapping, Validierung und Fehlerbehandlung
 * geprueft werden.
 */
@WebMvcTest(BookController.class)
class BookControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    @Test
    void createBookReturns201() throws Exception {
        BookRequest request = new BookRequest("Clean Code", "Robert C. Martin", "978-0132350884", 2008);
        BookResponse response = new BookResponse(1L, "Clean Code", "Robert C. Martin", "978-0132350884", 2008);
        given(bookService.create(any(BookRequest.class))).willReturn(response);

        mockMvc.perform(post("/api/books")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    void createBookWithBlankTitleReturns400() throws Exception {
        BookRequest invalidRequest = new BookRequest("", "Robert C. Martin", "978-0132350884", 2008);

        mockMvc.perform(post("/api/books")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllBooksReturnsList() throws Exception {
        given(bookService.findAll()).willReturn(List.of(
                new BookResponse(1L, "Clean Code", "Robert C. Martin", "978-0132350884", 2008)
        ));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"));
    }

    @Test
    void getBookByIdReturnsBookWhenFound() throws Exception {
        given(bookService.findById(eq(1L)))
                .willReturn(new BookResponse(1L, "Clean Code", "Robert C. Martin", "978-0132350884", 2008));

        mockMvc.perform(get("/api/books/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    void getBookByIdReturns404WhenNotFound() throws Exception {
        willThrow(new BookNotFoundException(999L)).given(bookService).findById(eq(999L));

        mockMvc.perform(get("/api/books/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBookReturns204() throws Exception {
        mockMvc.perform(delete("/api/books/{id}", 1L))
                .andExpect(status().isNoContent());
    }
}
