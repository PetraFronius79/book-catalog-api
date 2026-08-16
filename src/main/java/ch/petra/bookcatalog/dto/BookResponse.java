package ch.petra.bookcatalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A book as returned by the API")
public record BookResponse(

        @Schema(description = "Server-generated identifier", example = "1")
        Long id,

        @Schema(description = "Title of the book", example = "Clean Code")
        String title,

        @Schema(description = "Author of the book", example = "Robert C. Martin")
        String author,

        @Schema(description = "ISBN-13 of the book", example = "978-0132350884")
        String isbn,

        @Schema(description = "Year the book was published", example = "2008")
        Integer publicationYear
) {
}
