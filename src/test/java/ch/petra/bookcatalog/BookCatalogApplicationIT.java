package ch.petra.bookcatalog;

import ch.petra.bookcatalog.dto.BookRequest;
import ch.petra.bookcatalog.dto.BookResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integrationstest: startet die komplette Applikation auf einem zufaelligen
 * Port und durchlaeuft den kompletten CRUD-Lifecycle ueber echtes HTTP.
 * Zusaetzlich wird geprueft, dass die OpenAPI-Doku und die Swagger-UI
 * erreichbar sind -- genau das, was spaeter auch im Docker-Container
 * unter http://localhost:8080/swagger-ui.html verfuegbar sein wird.
 *
 * Hinweis: Der Port wird ueber @Value("${local.server.port}") gelesen statt
 * ueber die Annotation @LocalServerPort, da deren Java-Package sich zwischen
 * Spring-Boot-Versionen verschoben hat. @Value ist die stabile Variante.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookCatalogApplicationIT {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    @Test
    void fullCrudLifecycle() {
        BookRequest createRequest = new BookRequest("Clean Code", "Robert C. Martin", "978-0132350884", 2008);

        ResponseEntity<BookResponse> createResponse =
                restTemplate.postForEntity(baseUrl() + "/api/books", createRequest, BookResponse.class);
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long id = createResponse.getBody().id();
        assertThat(id).isNotNull();

        ResponseEntity<BookResponse> getResponse =
                restTemplate.getForEntity(baseUrl() + "/api/books/" + id, BookResponse.class);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().title()).isEqualTo("Clean Code");

        BookRequest updateRequest = new BookRequest("Clean Code (2nd Edition)", "Robert C. Martin", "978-0132350884", 2009);
        restTemplate.put(baseUrl() + "/api/books/" + id, updateRequest);

        ResponseEntity<BookResponse> afterUpdate =
                restTemplate.getForEntity(baseUrl() + "/api/books/" + id, BookResponse.class);
        assertThat(afterUpdate.getBody().title()).isEqualTo("Clean Code (2nd Edition)");

        restTemplate.delete(baseUrl() + "/api/books/" + id);

        ResponseEntity<String> afterDelete =
                restTemplate.getForEntity(baseUrl() + "/api/books/" + id, String.class);
        assertThat(afterDelete.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void openApiDocsAreReachable() {
        ResponseEntity<String> response = restTemplate.getForEntity(baseUrl() + "/v3/api-docs", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"title\":\"Book Catalog API\"");
    }

    @Test
    void swaggerUiIsReachable() {
        ResponseEntity<String> response = restTemplate.getForEntity(baseUrl() + "/swagger-ui/index.html", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
