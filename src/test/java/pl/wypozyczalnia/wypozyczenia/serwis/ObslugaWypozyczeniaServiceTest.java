package pl.wypozyczalnia.wypozyczenia.serwis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.flota.api.DaneSamochodu;
import pl.wypozyczalnia.flota.api.KatalogSamochodow;
import pl.wypozyczalnia.wspolne.blad.BrakZasobuException;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;
import pl.wypozyczalnia.wypozyczenia.model.StatusWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.model.Wypozyczenie;
import pl.wypozyczalnia.wypozyczenia.repozytorium.WypozyczenieRepository;
import pl.wypozyczalnia.wypozyczenia.serwis.cena.KalkulatorKary;

class ObslugaWypozyczeniaServiceTest {

	private static final LocalDate DZISIAJ = LocalDate.of(2029, 5, 15);
	private static final BigDecimal STAWKA = new BigDecimal("100.00");

	private final WypozyczenieRepository repozytorium = mock(WypozyczenieRepository.class);
	private final KatalogSamochodow katalog = mock(KatalogSamochodow.class);
	private final ObslugaWypozyczeniaService serwis = new ObslugaWypozyczeniaService(repozytorium, katalog,
			new KalkulatorKary(), Clock.fixed(Instant.parse("2029-05-15T10:00:00Z"), ZoneOffset.UTC));

	@BeforeEach
	void samochodJestDostepny() {
		when(katalog.znajdz(7L)).thenReturn(Optional.of(utworzSamochod(true)));
	}

	@Test
	void wydajeSamochodZRezerwacji() {
		przygotujWRepozytorium(utworzRezerwacje(DZISIAJ, DZISIAJ.plusDays(2)));

		assertThat(serwis.wydaj(1L).status()).isEqualTo(StatusWypozyczenia.WYDANE);
	}

	@Test
	void nieWydajeSamochoduNiedostepnegoWeFlocie() {
		Wypozyczenie wypozyczenie = przygotujWRepozytorium(utworzRezerwacje(DZISIAJ, DZISIAJ.plusDays(2)));
		when(katalog.znajdz(7L)).thenReturn(Optional.of(utworzSamochod(false)));

		assertThatThrownBy(() -> serwis.wydaj(1L)).isInstanceOf(KonfliktException.class);
		assertThat(wypozyczenie.getStatus()).isEqualTo(StatusWypozyczenia.REZERWACJA);
	}

	@Test
	void nieWydajeSamochoduNiezwroconegoPrzezPoprzedniegoKlienta() {
		przygotujWRepozytorium(utworzRezerwacje(DZISIAJ, DZISIAJ.plusDays(2)));
		when(repozytorium.existsBySamochodIdAndStatusAndIdNot(7L, StatusWypozyczenia.WYDANE, null))
				.thenReturn(true);

		assertThatThrownBy(() -> serwis.wydaj(1L))
				.isInstanceOf(KonfliktException.class)
				.hasMessageContaining("nie zostal jeszcze zwrocony");
	}

	@Test
	void spoznionyZwrotNaliczaKare() {
		Wypozyczenie wypozyczenie = utworzRezerwacje(DZISIAJ.minusDays(5), DZISIAJ.minusDays(2));
		wypozyczenie.wydaj(DZISIAJ.minusDays(5));
		przygotujWRepozytorium(wypozyczenie);

		DaneWypozyczenia wynik = serwis.zwroc(1L);

		assertThat(wynik.status()).isEqualTo(StatusWypozyczenia.ZAKONCZONE);
		assertThat(wynik.dataZwrotu()).isEqualTo(DZISIAJ);
		assertThat(wynik.kara()).isEqualTo(new BigDecimal("300.00"));
	}

	@Test
	void anulujeRezerwacje() {
		przygotujWRepozytorium(utworzRezerwacje(DZISIAJ.plusDays(3), DZISIAJ.plusDays(5)));

		assertThat(serwis.anuluj(1L).status()).isEqualTo(StatusWypozyczenia.ANULOWANE);
	}

	@Test
	void nieznaneWypozyczenieDajeBrakZasobu() {
		assertThatThrownBy(() -> serwis.wydaj(99L)).isInstanceOf(BrakZasobuException.class);
		assertThatThrownBy(() -> serwis.zwroc(99L)).isInstanceOf(BrakZasobuException.class);
		assertThatThrownBy(() -> serwis.anuluj(99L)).isInstanceOf(BrakZasobuException.class);
	}

	private Wypozyczenie przygotujWRepozytorium(Wypozyczenie wypozyczenie) {
		when(repozytorium.znajdzDoZmiany(1L)).thenReturn(Optional.of(wypozyczenie));
		return wypozyczenie;
	}

	private Wypozyczenie utworzRezerwacje(LocalDate od, LocalDate dataDo) {
		return new Wypozyczenie(3L, 7L, od, dataDo, STAWKA, Instant.parse("2029-05-01T10:00:00Z"));
	}

	private DaneSamochodu utworzSamochod(boolean dostepny) {
		return new DaneSamochodu(7L, "LU12345", "Toyota", "Yaris", STAWKA, dostepny);
	}

}
