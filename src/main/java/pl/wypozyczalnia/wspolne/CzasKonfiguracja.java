package pl.wypozyczalnia.wspolne;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Serwisy dostaja zegar przez konstruktor, dzieki czemu testy moga ustalic dzisiejsza date.
 */
@Configuration
public class CzasKonfiguracja {

	private static final ZoneId STREFA_WYPOZYCZALNI = ZoneId.of("Europe/Warsaw");

	@Bean
	Clock zegar() {
		return Clock.system(STREFA_WYPOZYCZALNI);
	}

}
