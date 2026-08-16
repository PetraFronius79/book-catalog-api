package ch.petra.bookcatalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * Eingehende Daten fuer Create/Update. Bewusst von BookResponse getrennt,
 * da die Client-seitige Sicht (kein id-Feld, dafuer Validierung) nicht
 * identisch mit der Server-Antwort ist.
 */
@Schema(description = "Data required to create or update a book")
public record BookRequest(

        @Schema(description = "Title of the book", example = "Clean Code")
        @NotBlank(message = "Title must not be blank")
        String title,

        @Schema(description = "Author of the book", example = "Robert C. Martin")
        @NotBlank(message = "Author must not be blank")
        String author,

        @Schema(description = "ISBN-13 of the book", example = "978-0132350884")
        @NotBlank(message = "ISBN must not be blank")
        String isbn,

        @Schema(description = "Year the book was published", example = "2008")
        @Positive(message = "Publication year must be positive")
        Integer publicationYear
) {
}
