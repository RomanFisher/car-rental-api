package pl.wypozyczalnia.wypozyczenia.serwis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.dao.DataIntegrityViolationException;
import pl.wypozyczalnia.flota.api.DaneSamochodu;
import pl.wypozyczalnia.flota.api.KatalogSamochodow;
import pl.wypozyczalnia.klienci.api.WeryfikacjaKlientow;
import pl.wypozyczalnia.klienci.api.WynikWeryfikacji;
import pl.wypozyczalnia.wspolne.blad.BrakZasobuException;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;
import pl.wypozyczalnia.wspolne.blad.NaruszenieRegulException;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;
import pl.wypozyczalnia.wypozyczenia.model.StatusWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.model.Wypozyczenie;
import pl.wypozyczalnia.wypozyczenia.repozytorium.WypozyczenieRepository;
import pl.wypozyczalnia.wypozyczenia.serwis.cena.KalkulatorCeny;

class RezerwacjaServiceTest {

	private static final Instant TERAZ = Instant.parse("2029-05-01T10:00:00.123456789Z");
	private static final LocalDate DZISIAJ = LocalDate.of(2029, 5, 1);
	private static final LocalDate OD = LocalDate.of(2029, 5, 10);
	private static final LocalDate DO = LocalDate.of(2029, 5, 12);
	private static final BigDecimal STAWKA = new BigDecimal("100.00");
	private static final BigDecimal CENA = new BigDecimal("200.00");
	private static final DaneRezerwacji REZERWACJA = new DaneRezerwacji(3L, 7L, OD, DO);

	private final KatalogSamochodow katalog = mock(KatalogSamochodow.class);
	private final WeryfikacjaKlientow weryfikacja = mock(WeryfikacjaKlientow.class);
	private final DostepnoscService dostepnosc = mock(DostepnoscService.class);
	private final KalkulatorCeny kalkulator = mock(KalkulatorCeny.class);
	private final WypozyczenieRepository repozytorium = mock(WypozyczenieRepository.class);
	private final RezerwacjaService serwis = new RezerwacjaService(katalog, weryfikacja, dostepnosc,
			kalkulator, repozytorium, Clock.fixed(TERAZ, ZoneOffset.UTC));

	@BeforeEach
	void wszystkoPozwalaNaRezerwacje() {
		when(katalog.znajdz(7L)).thenReturn(Optional.of(utworzSamochod(true)));
		when(weryfikacja.sprawdz(3L, OD, DO)).thenReturn(new WynikWeryfikacji(true, List.of()));
		when(kalkulator.obliczCene(STAWKA, OD, DO)).thenReturn(CENA);
		when(repozytorium.saveAndFlush(any(Wypozyczenie.class)))
				.thenAnswer(wywolanie -> wywolanie.getArgument(0));
	}

	@Test
	void zapisujeRezerwacjeZCenaZKalkulatora() {
		DaneWypozyczenia wynik = serwis.zarezerwuj(REZERWACJA);

		assertThat(wynik.klientId()).isEqualTo(3L);
		assertThat(wynik.samochodId()).isEqualTo(7L);
		assertThat(wynik.status()).isEqualTo(StatusWypozyczenia.REZERWACJA);
		assertThat(wynik.cenaPlanowana()).isEqualTo(CENA);
		// baza przechowuje czas z dokladnoscia do mikrosekund
		assertThat(wynik.utworzono()).isEqualTo(Instant.parse("2029-05-01T10:00:00.123456Z"));
	}

	@Test
	void pozwalaZaczacWypozyczenieDzisiaj() {
		when(weryfikacja.sprawdz(3L, DZISIAJ, DO)).thenReturn(new WynikWeryfikacji(true, List.of()));
		when(kalkulator.obliczCene(STAWKA, DZISIAJ, DO)).thenReturn(CENA);

		assertThat(serwis.zarezerwuj(new DaneRezerwacji(3L, 7L, DZISIAJ, DO)).dataOd()).isEqualTo(DZISIAJ);
	}

	@ParameterizedTest
	@CsvSource({
			"2029-04-30, 2029-05-12",
			"2029-05-10, 2029-05-10",
			"2029-05-12, 2029-05-10",
			"2029-05-10, 2034-05-02"
	})
	void odrzucaNiepoprawnyTermin(LocalDate dataOd, LocalDate dataDo) {
		assertThatThrownBy(() -> serwis.zarezerwuj(new DaneRezerwacji(3L, 7L, dataOd, dataDo)))
				.isInstanceOf(NiepoprawneDaneException.class);
		verifyNoInteractions(katalog, weryfikacja, repozytorium);
	}

	@Test
	void pozwalaZakonczycWypozyczenieDokladnieZaPiecLat() {
		LocalDate zaPiecLat = DZISIAJ.plusYears(5);
		when(weryfikacja.sprawdz(3L, OD, zaPiecLat)).thenReturn(new WynikWeryfikacji(true, List.of()));
		when(kalkulator.obliczCene(STAWKA, OD, zaPiecLat)).thenReturn(CENA);

		assertThat(serwis.zarezerwuj(new DaneRezerwacji(3L, 7L, OD, zaPiecLat)).dataDo()).isEqualTo(zaPiecLat);
	}

	@Test
	void przyjmujeNajwiekszaCeneMieszczacaSieWBazie() {
		BigDecimal najwieksza = new BigDecimal("99999999.99");
		when(kalkulator.obliczCene(STAWKA, OD, DO)).thenReturn(najwieksza);

		assertThat(serwis.zarezerwuj(REZERWACJA).cenaPlanowana()).isEqualTo(najwieksza);
	}

	@Test
	void odrzucaCeneKtoraNieMiesciSieWBazie() {
		when(kalkulator.obliczCene(STAWKA, OD, DO)).thenReturn(new BigDecimal("100000000.00"));

		odrzuca(NiepoprawneDaneException.class);
	}

	@Test
	void nieMoznaZarezerwowacNieistniejacegoSamochodu() {
		when(katalog.znajdz(7L)).thenReturn(Optional.empty());

		odrzuca(BrakZasobuException.class);
	}

	@Test
	void nieMoznaZarezerwowacSamochoduNiedostepnegoWeFlocie() {
		when(katalog.znajdz(7L)).thenReturn(Optional.of(utworzSamochod(false)));

		odrzuca(KonfliktException.class);
	}

	@Test
	void nieMoznaZarezerwowacZajetegoSamochodu() {
		when(dostepnosc.czyZajety(7L, new TerminWypozyczenia(OD, DO))).thenReturn(true);

		odrzuca(KonfliktException.class);
	}

	@Test
	void nieMoznaZarezerwowacDlaNieistniejacegoKlienta() {
		when(weryfikacja.sprawdz(3L, OD, DO)).thenReturn(new WynikWeryfikacji(false, List.of()));

		odrzuca(BrakZasobuException.class);
	}

	@Test
	void odmowaWeryfikacjiPrzekazujeWszystkiePowody() {
		List<String> powody = List.of("Klient jest zablokowany.", "Prawo jazdy straci waznosc.");
		when(weryfikacja.sprawdz(3L, OD, DO)).thenReturn(new WynikWeryfikacji(true, powody));

		assertThatThrownBy(() -> serwis.zarezerwuj(REZERWACJA))
				.isInstanceOfSatisfying(NaruszenieRegulException.class,
						wyjatek -> assertThat(wyjatek.getPowody()).isEqualTo(powody));
		verify(repozytorium, never()).saveAndFlush(any());
	}

	@Test
	void rownoleglaRezerwacjaTegoTerminuDajeKonflikt() {
		when(repozytorium.saveAndFlush(any(Wypozyczenie.class)))
				.thenThrow(utworzBladBazy("23P01"));

		assertThatThrownBy(() -> serwis.zarezerwuj(REZERWACJA)).isInstanceOf(KonfliktException.class);
	}

	@Test
	void innychNaruszenBazyNieZamieniaNaKonflikt() {
		DataIntegrityViolationException blad = utworzBladBazy("23514");
		when(repozytorium.saveAndFlush(any(Wypozyczenie.class))).thenThrow(blad);

		assertThatThrownBy(() -> serwis.zarezerwuj(REZERWACJA)).isSameAs(blad);
	}

	private void odrzuca(Class<? extends RuntimeException> typ) {
		assertThatThrownBy(() -> serwis.zarezerwuj(REZERWACJA)).isInstanceOf(typ);
		verify(repozytorium, never()).saveAndFlush(any());
	}

	private DaneSamochodu utworzSamochod(boolean dostepny) {
		return new DaneSamochodu(7L, "LU12345", "Toyota", "Yaris", STAWKA, dostepny);
	}

	private DataIntegrityViolationException utworzBladBazy(String kodPostgresql) {
		return new DataIntegrityViolationException("Blad bazy", new SQLException("Blad bazy", kodPostgresql));
	}

}
