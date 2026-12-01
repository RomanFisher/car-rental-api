package pl.wypozyczalnia.wypozyczenia.serwis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.flota.api.DaneSamochodu;
import pl.wypozyczalnia.flota.api.KatalogSamochodow;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;
import pl.wypozyczalnia.wypozyczenia.repozytorium.WypozyczenieRepository;

class DostepnoscServiceTest {

	private static final LocalDate DZISIAJ = LocalDate.of(2029, 5, 1);
	private static final TerminWypozyczenia TERMIN =
			new TerminWypozyczenia(LocalDate.of(2029, 5, 10), LocalDate.of(2029, 5, 12));

	private final KatalogSamochodow katalog = mock(KatalogSamochodow.class);
	private final WypozyczenieRepository repozytorium = mock(WypozyczenieRepository.class);
	private final DostepnoscService serwis = new DostepnoscService(katalog, repozytorium,
			Clock.fixed(Instant.parse("2029-05-01T10:00:00Z"), ZoneOffset.UTC));

	@Test
	void pomijaSamochodyZajeteWTerminie() {
		when(katalog.pobierzDostepneDoWynajmu()).thenReturn(List.of(utworzSamochod(1L), utworzSamochod(2L)));
		when(repozytorium.znajdzZajeteSamochody(TERMIN.dataOd(), TERMIN.dataDo(), DZISIAJ))
				.thenReturn(Set.of(1L));

		assertThat(serwis.pobierzWolneSamochody(TERMIN)).containsExactly(utworzSamochod(2L));
	}

	@Test
	void odrzucaTerminZPrzeszlosci() {
		TerminWypozyczenia miniony = new TerminWypozyczenia(DZISIAJ.minusDays(1), DZISIAJ.plusDays(1));

		assertThatThrownBy(() -> serwis.pobierzWolneSamochody(miniony))
				.isInstanceOf(NiepoprawneDaneException.class);
		verifyNoInteractions(katalog, repozytorium);
	}

	private DaneSamochodu utworzSamochod(Long id) {
		return new DaneSamochodu(id, "LU" + id, "Toyota", "Yaris", BigDecimal.TEN, true);
	}

}
