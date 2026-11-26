package pl.wypozyczalnia.konfiguracja;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DokumentacjaApiKonfiguracja {

	@Bean
	OpenAPI opisApi() {
		return new OpenAPI().info(new Info()
				.title("Wypozyczalnia samochodow")
				.description("REST API wypozyczalni samochodow: flota, klienci i wypozyczenia")
				.version("v1"));
	}

}
