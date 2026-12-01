package pl.wypozyczalnia.wypozyczenia.repozytorium;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;
import pl.wypozyczalnia.wypozyczenia.model.StatusWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.model.Wypozyczenie;

@SpringBootTest
@Import(KonfiguracjaBazyTestowej.class)
@Transactional
class WypozyczenieRepositoryIT {

	private static final Long KLIENT = 1L;
	private static final Long SAMOCHOD = 7L;
	private static final Long INNY_SAMOCHOD = 8L;
	private static final LocalDate POCZATEK = LocalDate.of(2027, 5, 10);
	private static final LocalDate KONIEC = LocalDate.of(2027, 5, 15);
	private static final BigDecimal CENA = new BigDecimal("750.00");
	private static final Instant UTWORZONO = Instant.parse("2027-05-01T10:15:30Z");
	private static final LocalDate DZISIAJ = LocalDate.of(2027, 5, 1);

	@Autowired
	private WypozyczenieRepository repozytorium;

	@Autowired
	private EntityManager menedzerEncji;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void zapisujeIOdczytujeNowaRezerwacje() {
		Long id = zapiszRezerwacje(POCZATEK, KONIEC).getId();
		menedzerEncji.clear();

		Wypozyczenie odczytane = repozytorium.findById(id).orElseThrow();

		assertThat(odczytane.getKlientId()).isEqualTo(KLIENT);
		assertThat(odczytane.getSamochodId()).isEqualTo(SAMOCHOD);
		assertThat(odczytane.getDataOd()).isEqualTo(POCZATEK);
		assertThat(odczytane.getDataDo()).isEqualTo(KONIEC);
		assertThat(odczytane.getDataZwrotu()).isNull();
		assertThat(odczytane.getStatus()).isEqualTo(StatusWypozyczenia.REZERWACJA);
		assertThat(odczytane.getCenaPlanowana()).isEqualTo(CENA);
		assertThat(odczytane.getKara()).isEqualTo(new BigDecimal("0.00"));
		assertThat(odczytane.getUtworzono()).isEqualTo(UTWORZONO);
	}

	@ParameterizedTest(name = "{0}: {1} - {2}")
	@CsvSource({
			"w srodku,           2027-05-11, 2027-05-14",
			"ten sam termin,     2027-05-10, 2027-05-15",
			"obejmuje caly,      2027-05-08, 2027-05-18",
			"zachodzi poczatkiem, 2027-05-08, 2027-05-11",
			"zachodzi koncem,    2027-05-14, 2027-05-18"
	})
	void znajdujeWypozyczenieNakladajaceSieNaTermin(String opis, LocalDate dataOd, LocalDate dataDo) {
		zapiszRezerwacje(POCZATEK, KONIEC);

		assertThat(pobierzZajete(dataOd, dataDo)).containsExactly(SAMOCHOD);
	}

	@ParameterizedTest(name = "{0}: {1} - {2}")
	@CsvSource({
			"przed,                2027-05-01, 2027-05-05",
			"po,                   2027-05-20, 2027-05-25",
			"konczy w dniu wydania, 2027-05-05, 2027-05-10",
			"zaczyna w dniu zwrotu, 2027-05-15, 2027-05-20"
	})
	void pomijaWypozyczenieSpozaTerminu(String opis, LocalDate dataOd, LocalDate dataDo) {
		zapiszRezerwacje(POCZATEK, KONIEC);

		assertThat(pobierzZajete(dataOd, dataDo)).isEmpty();
	}

	@Test
	void zwracaKazdyZajetySamochodTylkoRaz() {
		zapiszRezerwacje(POCZATEK, KONIEC);
		zapiszRezerwacje(KONIEC, KONIEC.plusDays(3));
		repozytorium.saveAndFlush(
				new Wypozyczenie(KLIENT, INNY_SAMOCHOD, POCZATEK, KONIEC, CENA, UTWORZONO));

		assertThat(pobierzZajete(POCZATEK, KONIEC.plusDays(1)))
				.containsExactlyInAnyOrder(SAMOCHOD, INNY_SAMOCHOD);
	}

	@Test
	void wydaneWypozyczenieNadalZajmujeSamochod() {
		ustawStatus(zapiszRezerwacje(POCZATEK, KONIEC), StatusWypozyczenia.WYDANE);

		assertThat(pobierzZajete(POCZATEK, KONIEC)).containsExactly(SAMOCHOD);
	}

	@ParameterizedTest
	@EnumSource(names = {"ZAKONCZONE", "ANULOWANE"})
	void pomijaNieaktywneWypozyczenie(StatusWypozyczenia status) {
		ustawStatus(zapiszRezerwacje(POCZATEK, KONIEC), status);

		assertThat(pobierzZajete(POCZATEK, KONIEC)).isEmpty();
	}

	@Test
	void samochodNiezwroconyPoTerminieJestZajetyWKazdymTerminie() {
		ustawStatus(zapiszRezerwacje(POCZATEK, KONIEC), StatusWypozyczenia.WYDANE);

		assertThat(pobierzZajeteMiesiacPozniej()).containsExactly(SAMOCHOD);
	}

	@Test
	void wDniuZwrotuSamochodNieJestJeszczeSpozniony() {
		ustawStatus(zapiszRezerwacje(POCZATEK, KONIEC), StatusWypozyczenia.WYDANE);

		assertThat(repozytorium.znajdzZajeteSamochody(KONIEC, KONIEC.plusDays(2), KONIEC)).isEmpty();
	}

	@Test
	void nieodebranaRezerwacjaPoTerminieNieBlokujeSamochodu() {
		zapiszRezerwacje(POCZATEK, KONIEC);

		assertThat(pobierzZajeteMiesiacPozniej()).isEmpty();
	}

	@Test
	void bazaOdrzucaNakladajaceSieAktywneWypozyczeniaSamochodu() {
		zapiszRezerwacje(POCZATEK, KONIEC);

		assertThatThrownBy(() -> zapiszRezerwacje(KONIEC.minusDays(1), KONIEC.plusDays(2)))
				.isInstanceOf(DataIntegrityViolationException.class)
				.hasMessageContaining("ex_wypozyczenie_nakladanie");
	}

	@Test
	void bazaPozwalaZarezerwowacTerminPoAnulowaniu() {
		ustawStatus(zapiszRezerwacje(POCZATEK, KONIEC), StatusWypozyczenia.ANULOWANE);

		zapiszRezerwacje(POCZATEK, KONIEC);

		assertThat(pobierzZajete(POCZATEK, KONIEC)).containsExactly(SAMOCHOD);
	}

	@Test
	void bazaOdrzucaTerminBezAniJednejDoby() {
		assertThatThrownBy(() -> zapiszRezerwacje(POCZATEK, POCZATEK))
				.isInstanceOf(DataIntegrityViolationException.class)
				.hasMessageContaining("ck_wypozyczenie_termin");
	}

	private Set<Long> pobierzZajete(LocalDate dataOd, LocalDate dataDo) {
		return repozytorium.znajdzZajeteSamochody(dataOd, dataDo, DZISIAJ);
	}

	// Sprawdzane dzien po planowanym zwrocie, dla terminu o miesiac pozniejszego.
	private Set<Long> pobierzZajeteMiesiacPozniej() {
		LocalDate dzisiaj = KONIEC.plusDays(1);
		return repozytorium.znajdzZajeteSamochody(KONIEC.plusMonths(1), KONIEC.plusMonths(2), dzisiaj);
	}

	private Wypozyczenie zapiszRezerwacje(LocalDate dataOd, LocalDate dataDo) {
		return repozytorium.saveAndFlush(new Wypozyczenie(KLIENT, SAMOCHOD, dataOd, dataDo, CENA, UTWORZONO));
	}

	// Zmiany statusu w kodzie aplikacji powstana pozniej, dlatego test ustawia status w bazie.
	private void ustawStatus(Wypozyczenie wypozyczenie, StatusWypozyczenia status) {
		jdbcTemplate.update("UPDATE wypozyczenia.wypozyczenie SET status = ? WHERE id = ?",
				status.name(), wypozyczenie.getId());
	}

}
