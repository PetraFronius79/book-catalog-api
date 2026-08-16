package ch.petra.bookcatalog.service;

import ch.petra.bookcatalog.dto.BookRequest;
import ch.petra.bookcatalog.dto.BookResponse;
import ch.petra.bookcatalog.exception.BookNotFoundException;
import ch.petra.bookcatalog.model.Book;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-Memory-"Persistenz" ueber eine ConcurrentHashMap. Reicht fuer diese
 * Demo voellig aus und haelt den Fokus auf REST + Swagger + Docker, statt
 * zusaetzlich noch eine Datenbank ins Spiel zu bringen. Ein Wechsel auf
 * Spring Data JPA waere ein guter naechster Lernschritt.
 */
@Service
public class BookService {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public BookResponse create(BookRequest request) {
        long id = idSequence.incrementAndGet();
        Book book = new Book(id, request.title(), request.author(), request.isbn(), request.publicationYear());
        books.put(id, book);
        return toResponse(book);
    }

    public List<BookResponse> findAll() {
        return books.values().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public BookResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    public BookResponse update(Long id, BookRequest request) {
        Book existing = getOrThrow(id);
        existing.setTitle(request.title());
        existing.setAuthor(request.author());
        existing.setIsbn(request.isbn());
        existing.setPublicationYear(request.publicationYear());
        return toResponse(existing);
    }

    public void delete(Long id) {
        if (books.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
    }

    private Book getOrThrow(Long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), book.getPublicationYear());
    }
}
