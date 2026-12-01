package pl.wypozyczalnia.klienci.serwis;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.klienci.model.Klient;
import pl.wypozyczalnia.klienci.repozytorium.KlientRepository;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;

class KlientServiceTest {

	private final KlientRepository repozytorium = mock(KlientRepository.class);
	private final Clock zegar = Clock.fixed(Instant.parse("2025-01-01T12:00:00Z"), ZoneOffset.UTC);
	private final KlientService serwis = new KlientService(repozytorium, zegar);

	@Test
	void odrzucaDateWaznosciPrzedWydaniem() {
		DaneRejestracjiKlienta dane = utworzNoweDane(LocalDate.of(2015, 3, 1), LocalDate.of(2015, 2, 28));

		assertThatThrownBy(() -> serwis.zarejestruj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessageContaining("Data waznosci");
		verifyNoInteractions(repozytorium);
	}

	@Test
	void odrzucaPrzyszlaDateWydania() {
		DaneRejestracjiKlienta dane = utworzNoweDane(LocalDate.of(2025, 1, 2), LocalDate.of(2035, 1, 2));

		assertThatThrownBy(() -> serwis.zarejestruj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessageContaining("Data wydania");
		verifyNoInteractions(repozytorium);
	}

	@Test
	void odrzucaDzisiejszaDateUrodzenia() {
		LocalDate dzisiaj = LocalDate.now(zegar);
		DaneRejestracjiKlienta dane = utworzNoweDane(dzisiaj, dzisiaj, dzisiaj.plusYears(1));

		assertThatThrownBy(() -> serwis.zarejestruj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessageContaining("Data urodzenia");
		verifyNoInteractions(repozytorium);
	}

	@Test
	void odrzucaPrawoJazdyWydaneWDniuUrodzenia() {
		LocalDate dataUrodzenia = LocalDate.of(1995, 1, 1);
		DaneRejestracjiKlienta dane = utworzNoweDane(dataUrodzenia, dataUrodzenia, LocalDate.of(2035, 1, 1));

		assertThatThrownBy(() -> serwis.zarejestruj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessageContaining("Data wydania");
		verifyNoInteractions(repozytorium);
	}

	@Test
	void odrzucaDateUrodzeniaSprzedRoku1900() {
		DaneRejestracjiKlienta dane = utworzNoweDane(
				LocalDate.of(1899, 12, 31), LocalDate.of(2015, 3, 1), LocalDate.of(2035, 3, 1));

		assertThatThrownBy(() -> serwis.zarejestruj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessageContaining("Data urodzenia");
		verifyNoInteractions(repozytorium);
	}

	@Test
	void odrzucaWaznoscPoRoku9999() {
		DaneRejestracjiKlienta dane = utworzNoweDane(LocalDate.of(2015, 3, 1), LocalDate.of(10000, 1, 1));

		assertThatThrownBy(() -> serwis.zarejestruj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessageContaining("Data waznosci");
		verifyNoInteractions(repozytorium);
	}

	@Test
	void przyjmujeDatyNaGranicachZakresu() {
		when(repozytorium.saveAndFlush(any(Klient.class))).thenAnswer(wywolanie -> wywolanie.getArgument(0));
		DaneRejestracjiKlienta dane = utworzNoweDane(
				LocalDate.of(1900, 1, 1), LocalDate.of(2015, 3, 1), LocalDate.of(9999, 12, 31));

		assertThatCode(() -> serwis.zarejestruj(dane)).doesNotThrowAnyException();
	}

	private DaneRejestracjiKlienta utworzNoweDane(LocalDate dataWydania, LocalDate dataWaznosci) {
		return utworzNoweDane(LocalDate.of(1995, 1, 1), dataWydania, dataWaznosci);
	}

	private DaneRejestracjiKlienta utworzNoweDane(
			LocalDate dataUrodzenia, LocalDate dataWydania, LocalDate dataWaznosci) {
		return new DaneRejestracjiKlienta("Ada", "Przykladowa", "ada@example.test", dataUrodzenia,
				"TEST-001", dataWydania, dataWaznosci);
	}

}
