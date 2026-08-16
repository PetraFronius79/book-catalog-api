package ch.petra.bookcatalog.model;

/**
 * Einfaches, veraenderliches Domaenen-Objekt fuer den In-Memory-Speicher.
 * Bewusst kein Record, da wir das Objekt beim Update in-place aendern.
 */
public class Book {

    private Long id;
    private String title;
    private String author;
    private String isbn;
    private Integer publicationYear;

    public Book() {
    }

    public Book(Long id, String title, String author, String isbn, Integer publicationYear) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publicationYear = publicationYear;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }
}
