package pl.wypozyczalnia.flota.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;

class SamochodTest {

	@Test
	void nowySamochodMaStatusDostepny() {
		Samochod samochod = utworzSamochod();

		assertThat(samochod.getStatus())
				.isEqualTo(StatusSamochodu.DOSTEPNY);
	}

	@ParameterizedTest
	@CsvSource({
		"DOSTEPNY, DOSTEPNY",
		"DOSTEPNY, W_SERWISIE",
		"DOSTEPNY, WYCOFANY",
		"W_SERWISIE, DOSTEPNY",
		"W_SERWISIE, W_SERWISIE",
		"W_SERWISIE, WYCOFANY",
		"WYCOFANY, WYCOFANY"
	})
	void pozwalaNaDozwolonePrzejscia(StatusSamochodu aktualny, StatusSamochodu nowyStatus) {
		Samochod samochod = utworzSamochod();
		samochod.zmienStatus(aktualny);

		samochod.zmienStatus(nowyStatus);

		assertThat(samochod.getStatus()).isEqualTo(nowyStatus);
	}

	@ParameterizedTest
	@EnumSource(value = StatusSamochodu.class, names = {"DOSTEPNY", "W_SERWISIE"})
	void odrzucaZmianeStatusuWycofanegoSamochodu(StatusSamochodu nowyStatus) {
		Samochod samochod = utworzSamochod();
		samochod.zmienStatus(StatusSamochodu.WYCOFANY);

		assertThatThrownBy(() -> samochod.zmienStatus(nowyStatus)).isInstanceOf(KonfliktException.class);
		assertThat(samochod.getStatus()).isEqualTo(StatusSamochodu.WYCOFANY);
	}

	private Samochod utworzSamochod() {
		Kategoria kategoria = new Kategoria("Ekonomiczna", new BigDecimal("100.00"));
		return new Samochod("LU12345", "Toyota", "Corolla", 2024, kategoria);
	}
}
