# book-catalog-api

Kleine Spring Boot REST-API zur Verwaltung eines Bücherkatalogs (CRUD),
mit Fokus auf **Swagger/OpenAPI-Dokumentation**. Daten liegen
in-memory (keine Datenbank nötig) — der Fokus liegt auf REST-Design,
automatisch generierter API-Doku und dem bereits bekannten
Docker-Deployment-Workflow.

## Was die App macht

CRUD-Endpoints unter `/api/books`:

| Methode | Pfad              | Zweck                          |
|---------|-------------------|----------------------------------|
| POST    | `/api/books`      | Neues Buch anlegen                |
| GET     | `/api/books`      | Alle Bücher auflisten             |
| GET     | `/api/books/{id}` | Ein Buch per ID abrufen           |
| PUT     | `/api/books/{id}` | Ein Buch aktualisieren            |
| DELETE  | `/api/books/{id}` | Ein Buch löschen                  |

Zusätzlich:

- `GET /actuator/health` — Actuator Health-Endpoint (auch für den Docker-`HEALTHCHECK`)
- `GET /v3/api-docs` — die generierte OpenAPI-Spezifikation als JSON
- `GET /swagger-ui.html` — interaktive Swagger-UI zum Ausprobieren der Endpoints im Browser

Validierung (`@Valid` + Jakarta Bean Validation) und einheitliche Fehler-
antworten im [RFC-7807-Format](https://www.rfc-editor.org/rfc/rfc7807)
(`ProblemDetail`, Spring-Boot-Bordmittel) sind ebenfalls eingebaut:
ein `POST`/`PUT` mit leerem Titel liefert `400` mit Details zu den
Validierungsfehlern, eine unbekannte ID liefert `404`.

## Projektstruktur

```
book-catalog-api/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── .dockerignore
└── src/
    ├── main/java/ch/petra/bookcatalog/
    │   ├── BookCatalogApplication.java
    │   ├── config/OpenApiConfig.java          (OpenAPI-Metadaten: Titel, Version, Beschreibung)
    │   ├── controller/BookController.java      (REST-Endpoints + Swagger-Annotationen)
    │   ├── dto/BookRequest.java                (Eingabe, mit Validierung)
    │   ├── dto/BookResponse.java                (Ausgabe)
    │   ├── exception/BookNotFoundException.java
    │   ├── exception/ApiExceptionHandler.java   (zentrale Fehlerbehandlung, ProblemDetail)
    │   ├── model/Book.java                      (internes Domänen-Objekt)
    │   └── service/BookService.java             (Business-Logik, In-Memory-Speicher)
    ├── main/resources/application.properties
    └── test/java/ch/petra/bookcatalog/
        ├── BookCatalogApplicationIT.java                 (voller CRUD-Flow + Swagger/OpenAPI erreichbar)
        ├── controller/BookControllerWebMvcTest.java       (@WebMvcTest mit MockMvc, Service gemockt)
        └── service/BookServiceTest.java                    (reiner Unit-Test)
```

## 1. Lokal bauen und testen (ohne Docker)

```bash
mvn clean test        # nur Tests
mvn clean package      # Tests + baut die JAR nach target/book-catalog-api.jar
mvn spring-boot:run    # startet die App lokal auf Port 8080
```

## 2. Swagger UI ausprobieren

Nach dem Start (egal ob via `mvn spring-boot:run` oder im Docker-Container)
im Browser öffnen:

```
http://localhost:8080/swagger-ui.html
```

Dort lassen sich alle Endpoints direkt ausprobieren ("Try it out"), inklusive
Beispiel-Requests und -Responses — sehr praktisch, um die API auch ohne
Postman/curl zu erkunden und um sie z. B. im Team zu demonstrieren.

Die rohe OpenAPI-Spezifikation (JSON) liegt unter:

```
http://localhost:8080/v3/api-docs
```

Diese Datei lässt sich z. B. auch in Postman importieren oder mit
`openapi-generator` nutzen, um automatisch einen Client zu generieren.

## 3. Endpoints per curl testen

```bash
# Buch anlegen
curl -X POST "http://localhost:8080/api/books" \
     -H "Content-Type: application/json" \
     -d '{"title":"Clean Code","author":"Robert C. Martin","isbn":"978-0132350884","publicationYear":2008}'

# Alle Bücher auflisten
curl "http://localhost:8080/api/books"

# Ein Buch abrufen (ID anpassen)
curl "http://localhost:8080/api/books/1"

# Ein Buch aktualisieren
curl -X PUT "http://localhost:8080/api/books/1" \
     -H "Content-Type: application/json" \
     -d '{"title":"Clean Code (2nd Edition)","author":"Robert C. Martin","isbn":"978-0132350884","publicationYear":2009}'

# Ein Buch löschen
curl -X DELETE "http://localhost:8080/api/books/1"

# Validierungsfehler provozieren (leerer Titel)
curl -X POST "http://localhost:8080/api/books" \
     -H "Content-Type: application/json" \
     -d '{"title":"","author":"Unbekannt","isbn":"000","publicationYear":2020}'
```

(Unter Windows PowerShell: `Invoke-RestMethod` statt `curl` verwenden.)

## 4. Docker-Image bauen und Container starten

Multi-Stage-Build, schlankes Runtime-Image, Healthcheck über `/actuator/health`.

```bash
docker build -t book-catalog-api:1.0 .
docker run -d --name book-catalog-api -p 8080:8080 book-catalog-api:1.0
```

Oder mit Compose:

```bash
docker compose up -d --build
```

Danach ist die Swagger-UI unter `http://localhost:8080/swagger-ui.html`
erreichbar — jetzt aus dem laufenden Container heraus, nicht mehr lokal via
`mvn spring-boot:run`.

## 5. In Docker Desktop überwachen

Tab **Containers** → `book-catalog-api` anklicken
→ **Logs** (Requests live mitverfolgen), **Stats** (CPU/Speicher), Health-
Status neben dem Container-Namen, **Inspect** für die volle Konfiguration.

## 6. Aufräumen

```bash
docker stop book-catalog-api
docker rm book-catalog-api
docker rmi book-catalog-api:1.0
```

Oder: `docker compose down`.

## Nächste Schritte (optional)

- In-Memory-Speicher durch Spring Data JPA + H2 (oder Postgres in einem
  zweiten Container) ersetzen — guter nächster Schritt Richtung
  Multi-Container-Setups mit `docker-compose.yml`.
- Die generierte OpenAPI-Spezifikation exportieren und einen Client damit
  generieren (`openapi-generator-cli`).
- Bean Validation um eigene Constraints erweitern (z. B. ISBN-Format-Check
  per `@Pattern`).
- Pagination für `GET /api/books` einbauen, sobald die Liste grösser wird.
