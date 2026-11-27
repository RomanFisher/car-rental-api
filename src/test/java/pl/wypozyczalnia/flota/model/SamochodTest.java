package pl.wypozyczalnia.flota.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class SamochodTest {

	@Test
	void nowySamochodMaStatusDostepny() {
		Kategoria kategoria = new Kategoria(
				"Ekonomiczna", new BigDecimal("100.00"));

		Samochod samochod = new Samochod(
				"LU12345", "Toyota", "Corolla", 2024, kategoria);

		assertThat(samochod.getStatus())
				.isEqualTo(StatusSamochodu.DOSTEPNY);
	}
}
