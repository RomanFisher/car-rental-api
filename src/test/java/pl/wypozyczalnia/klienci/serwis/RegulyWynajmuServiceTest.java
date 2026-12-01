package pl.wypozyczalnia.klienci.serwis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import pl.wypozyczalnia.klienci.model.Klient;
import pl.wypozyczalnia.klienci.serwis.reguly.BrakBlokadyKlienta;
import pl.wypozyczalnia.klienci.serwis.reguly.MinimalnyStazPrawaJazdy;
import pl.wypozyczalnia.klienci.serwis.reguly.MinimalnyWiekKlienta;
import pl.wypozyczalnia.klienci.serwis.reguly.RegulaWynajmu;
import pl.wypozyczalnia.klienci.serwis.reguly.WaznoscPrawaJazdy;

class RegulyWynajmuServiceTest {

	private static final Clock ZEGAR = Clock.fixed(Instant.parse("2027-05-01T12:00:00Z"), ZoneOffset.UTC);
	private static final LocalDate ROZPOCZECIE = LocalDate.now(ZEGAR).plusDays(9);
	private static final LocalDate ZWROT = ROZPOCZECIE.plusDays(2);
	private static final LocalDate URODZINY = ROZPOCZECIE.minusYears(21);
	private static final LocalDate WYDANIE_PRAWA_JAZDY = ROZPOCZECIE.minusYears(1);

	private final RegulaWynajmu wiek = new MinimalnyWiekKlienta();
	private final RegulaWynajmu staz = new MinimalnyStazPrawaJazdy();
	private final RegulaWynajmu waznosc = new WaznoscPrawaJazdy();
	private final RegulaWynajmu blokada = new BrakBlokadyKlienta();

	@Test
	void dopuszczaKlientaWDniuDwudziestychPierwszychUrodzin() {
		assertThat(wiek.sprawdz(utworzPoprawnegoKlienta(), ROZPOCZECIE, ZWROT)).isEmpty();
	}

	@Test
	void odrzucaKlientaDzienPrzedDwudziestymiPierwszymiUrodzinami() {
		assertThat(wiek.sprawdz(utworzPoprawnegoKlienta(), ROZPOCZECIE.minusDays(1), ZWROT)).isPresent();
	}

	@Test
	void dopuszczaKlientaWRoczniceWydaniaPrawaJazdy() {
		assertThat(staz.sprawdz(utworzPoprawnegoKlienta(), ROZPOCZECIE, ZWROT)).isEmpty();
	}

	@Test
	void odrzucaKlientaDzienPrzedRocznicaWydaniaPrawaJazdy() {
		assertThat(staz.sprawdz(utworzPoprawnegoKlienta(), ROZPOCZECIE.minusDays(1), ZWROT)).isPresent();
	}

	@Test
	void dopuszczaPrawoJazdyWazneWDniuZwrotu() {
		assertThat(waznosc.sprawdz(utworzPoprawnegoKlienta(), ROZPOCZECIE, ZWROT)).isEmpty();
	}

	@Test
	void odrzucaPrawoJazdyWygasajacePrzedZwrotem() {
		assertThat(waznosc.sprawdz(utworzPoprawnegoKlienta(), ROZPOCZECIE, ZWROT.plusDays(1))).isPresent();
	}

	@Test
	void dopuszczaNiezablokowanegoKlienta() {
		assertThat(blokada.sprawdz(utworzPoprawnegoKlienta(), ROZPOCZECIE, ZWROT)).isEmpty();
	}

	@Test
	void odrzucaZablokowanegoKlienta() {
		Klient klient = spy(utworzPoprawnegoKlienta());
		doReturn(true).when(klient).isZablokowany();

		assertThat(blokada.sprawdz(klient, ROZPOCZECIE, ZWROT)).contains("Klient jest zablokowany.");
	}

	@Test
	void zwracaPustaListeGdyWszystkieRegulySaSpelnione() {
		RegulyWynajmuService serwis = new RegulyWynajmuService(List.of(wiek, staz, waznosc, blokada));

		assertThat(serwis.zbierzPowodyOdmowy(utworzPoprawnegoKlienta(), ROZPOCZECIE, ZWROT)).isEmpty();
	}

	@Test
	void zwracaWszystkiePowodyOdmowyTakzeZDodatkowejReguly() {
		Klient klient = spy(utworzPoprawnegoKlienta());
		doReturn(true).when(klient).isZablokowany();
		RegulaWynajmu dodatkowa = (dane, dataOd, dataDo) -> Optional.of("Inna odmowa.");
		RegulyWynajmuService serwis = new RegulyWynajmuService(
				List.of(wiek, staz, waznosc, blokada, dodatkowa));

		List<String> powody = serwis.zbierzPowodyOdmowy(klient, ROZPOCZECIE.minusDays(1), ZWROT.plusDays(1));

		assertThat(powody)
				.containsExactly(
						"Klient musi miec co najmniej 21 lat w dniu rozpoczecia wynajmu.",
						"Prawo jazdy musi byc wydane co najmniej rok przed wynajmem.",
						"Prawo jazdy musi byc wazne do dnia zwrotu wlacznie.",
						"Klient jest zablokowany.",
						"Inna odmowa.");
	}

	@Test
	void springZnajdujeWszystkieReguly() {
		String pakiet = RegulaWynajmu.class.getPackageName();
		try (var kontekst = new AnnotationConfigApplicationContext(pakiet)) {
			assertThat(kontekst.getBeansOfType(RegulaWynajmu.class))
					.containsKeys("minimalnyWiekKlienta", "minimalnyStazPrawaJazdy")
					.containsKeys("waznoscPrawaJazdy", "brakBlokadyKlienta");
		}
	}

	private Klient utworzPoprawnegoKlienta() {
		return new Klient("Ada", "Przykladowa", "ada@example.test", URODZINY, "TEST-001",
				WYDANIE_PRAWA_JAZDY, ZWROT);
	}

}
