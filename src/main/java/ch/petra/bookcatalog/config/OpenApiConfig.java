package ch.petra.bookcatalog.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bookCatalogOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Book Catalog API")
                        .description("Small demo REST API for managing a book catalog. "
                                + "Built to practice REST design, OpenAPI/Swagger documentation and Docker deployment.")
                        .version("1.0.0")
                        .contact(new Contact().name("Petra Fronius")));
    }
}
