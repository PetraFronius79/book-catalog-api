package ch.petra.bookcatalog.service;

import ch.petra.bookcatalog.dto.BookRequest;
import ch.petra.bookcatalog.dto.BookResponse;
import ch.petra.bookcatalog.exception.BookNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Reiner Unit-Test ohne Spring-Kontext: prueft die Business-Logik isoliert.
 */
class BookServiceTest {

    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookService = new BookService();
    }

    @Test
    void createAssignsAnId() {
        BookResponse response = bookService.create(new BookRequest("Clean Code", "Robert C. Martin", "978-0132350884", 2008));

        assertThat(response.id()).isNotNull();
        assertThat(response.title()).isEqualTo("Clean Code");
    }

    @Test
    void findAllReturnsAllCreatedBooks() {
        bookService.create(new BookRequest("Clean Code", "Robert C. Martin", "978-0132350884", 2008));
        bookService.create(new BookRequest("Effective Java", "Joshua Bloch", "978-0134685991", 2018));

        assertThat(bookService.findAll()).hasSize(2);
    }

    @Test
    void findByIdReturnsBookWhenPresent() {
        BookResponse created = bookService.create(new BookRequest("Clean Code", "Robert C. Martin", "978-0132350884", 2008));

        BookResponse found = bookService.findById(created.id());

        assertThat(found).isEqualTo(created);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        assertThatThrownBy(() -> bookService.findById(999L))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void updateChangesExistingBook() {
        BookResponse created = bookService.create(new BookRequest("Clean Code", "Robert C. Martin", "978-0132350884", 2008));

        BookResponse updated = bookService.update(created.id(),
                new BookRequest("Clean Code (2nd Edition)", "Robert C. Martin", "978-0132350884", 2009));

        assertThat(updated.title()).isEqualTo("Clean Code (2nd Edition)");
        assertThat(updated.publicationYear()).isEqualTo(2009);
    }

    @Test
    void updateThrowsWhenNotFound() {
        assertThatThrownBy(() -> bookService.update(999L, new BookRequest("Title", "Author", "ISBN", 2020)))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void deleteRemovesBook() {
        BookResponse created = bookService.create(new BookRequest("Clean Code", "Robert C. Martin", "978-0132350884", 2008));

        bookService.delete(created.id());

        assertThatThrownBy(() -> bookService.findById(created.id()))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void deleteThrowsWhenNotFound() {
        assertThatThrownBy(() -> bookService.delete(999L))
                .isInstanceOf(BookNotFoundException.class);
    }
}
