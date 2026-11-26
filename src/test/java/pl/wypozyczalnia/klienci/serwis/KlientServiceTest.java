package pl.wypozyczalnia.klienci.serwis;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.klienci.repozytorium.KlientRepository;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;

class KlientServiceTest {

	private final KlientRepository repozytorium = mock(KlientRepository.class);
	private final Clock zegar = Clock.fixed(Instant.parse("2025-01-01T12:00:00Z"), ZoneOffset.UTC);
	private final KlientService serwis = new KlientService(repozytorium, zegar);

	@Test
	void odrzucaDateWaznosciPrzedWydaniem() {
		DaneRejestracjiKlienta dane = noweDane(LocalDate.of(2015, 3, 1), LocalDate.of(2015, 2, 28));

		assertThatThrownBy(() -> serwis.zarejestruj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessageContaining("Data waznosci");
		verifyNoInteractions(repozytorium);
	}

	@Test
	void odrzucaPrzyszlaDateWydania() {
		DaneRejestracjiKlienta dane = noweDane(LocalDate.of(2025, 1, 2), LocalDate.of(2035, 1, 2));

		assertThatThrownBy(() -> serwis.zarejestruj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessageContaining("Data wydania");
		verifyNoInteractions(repozytorium);
	}

	@Test
	void odrzucaDzisiejszaDateUrodzenia() {
		LocalDate dzisiaj = LocalDate.now(zegar);
		DaneRejestracjiKlienta dane = noweDane(dzisiaj, dzisiaj, dzisiaj.plusYears(1));

		assertThatThrownBy(() -> serwis.zarejestruj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessageContaining("Data urodzenia");
		verifyNoInteractions(repozytorium);
	}

	@Test
	void odrzucaPrawoJazdyWydaneWDniuUrodzenia() {
		LocalDate dataUrodzenia = LocalDate.of(1995, 1, 1);
		DaneRejestracjiKlienta dane = noweDane(dataUrodzenia, dataUrodzenia, LocalDate.of(2035, 1, 1));

		assertThatThrownBy(() -> serwis.zarejestruj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessageContaining("Data wydania");
		verifyNoInteractions(repozytorium);
	}

	private DaneRejestracjiKlienta noweDane(LocalDate dataWydania, LocalDate dataWaznosci) {
		return noweDane(LocalDate.of(1995, 1, 1), dataWydania, dataWaznosci);
	}

	private DaneRejestracjiKlienta noweDane(
			LocalDate dataUrodzenia, LocalDate dataWydania, LocalDate dataWaznosci) {
		return new DaneRejestracjiKlienta("Ada", "Przykladowa", "ada@example.test", dataUrodzenia,
				"TEST-001", dataWydania, dataWaznosci);
	}

}
