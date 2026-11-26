package pl.wypozyczalnia.klienci.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class WynikWeryfikacjiTest {

	@Test
	void istniejacyKlientBezPowodowOdmowyMozeWynajac() {
		WynikWeryfikacji wynik = new WynikWeryfikacji(true, List.of());

		assertThat(wynik.mozeWynajac()).isTrue();
	}

	@Test
	void powodOdmowyBlokujeWynajem() {
		WynikWeryfikacji wynik = new WynikWeryfikacji(true, List.of("Klient jest zablokowany"));

		assertThat(wynik.mozeWynajac()).isFalse();
	}

	@Test
	void nieistniejacyKlientNieMozeWynajac() {
		WynikWeryfikacji wynik = new WynikWeryfikacji(false, List.of());

		assertThat(wynik.mozeWynajac()).isFalse();
	}

}
