package pl.wypozyczalnia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Cala aplikacja przez HTTP: flota, klienci i wypozyczenia z baza w kontenerze. Test nie uzywa klas
 * modulow, tylko ich endpointow. Zegar jest atrapa, bo spozniony zwrot wymaga uplywu kilku dni.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(KonfiguracjaBazyTestowej.class)
class ScenariuszWypozyczalniIT {

	private static final LocalDate DZIEN_REZERWACJI = LocalDate.of(2029, 5, 10);
	private static final LocalDate PLANOWANY_ZWROT = DZIEN_REZERWACJI.plusDays(7);
	private static final LocalDate FAKTYCZNY_ZWROT = PLANOWANY_ZWROT.plusDays(2);
	private static final String WYPOZYCZENIA = "/api/wypozyczenia";

	@LocalServerPort
	private int port;

	@MockitoBean
	private Clock zegar;

	private RestClient http;

	@Test
	void samochodPrzechodziOdRezerwacjiDoSpoznionegoZwrotuZKara() {
		ustawDzisiaj(DZIEN_REZERWACJI);
		http = RestClient.builder()
				.baseUrl("http://127.0.0.1:" + port)
				.requestFactory(new JdkClientHttpRequestFactory())
				.build();
		Number samochodId = dodajSamochod();
		Number klientId = zarejestrujKlienta();
		assertThat(pobierzWolneSamochody()).contains(samochodId);

		String wypozyczenie = zarezerwuj(klientId, samochodId);
		assertThat(pobierzWolneSamochody()).doesNotContain(samochodId);
		assertThatExceptionOfType(HttpClientErrorException.Conflict.class)
				.isThrownBy(() -> zarezerwuj(klientId, samochodId));

		assertThat(wykonajOperacje(wypozyczenie, "wydanie")).containsEntry("status", "WYDANE");

		ustawDzisiaj(FAKTYCZNY_ZWROT);
		assertThat(wykonajOperacje(wypozyczenie, "zwrot"))
				.containsEntry("status", "ZAKONCZONE")
				.containsEntry("dataZwrotu", FAKTYCZNY_ZWROT.toString())
				// dwa dni spoznienia po 150% stawki 100
				.containsEntry("kara", 300.0);

		sprawdzHistorieKlienta(klientId);
	}

	private Number dodajSamochod() {
		Number kategoriaId = pobierzIdentyfikator(utworz("/api/kategorie",
				Map.of("nazwa", "Scenariusz W5", "stawkaDobowa", 100)));
		Map<String, Object> samochod = Map.of("numerRejestracyjny", "W5 SCEN1", "marka", "Toyota",
				"model", "Yaris", "rokProdukcji", 2024, "kategoriaId", kategoriaId);
		return pobierzIdentyfikator(utworz("/api/samochody", samochod));
	}

	private Number zarejestrujKlienta() {
		return pobierzIdentyfikator(utworz("/api/klienci", Map.of("imie", "Ada", "nazwisko", "Przykladowa",
				"email", "scenariusz-w5@example.test", "dataUrodzenia", "1995-04-12",
				"numerPrawaJazdy", "TEST-W5-001", "prawoJazdyOd", "2015-06-10",
				"prawoJazdyWazneDo", "2035-06-10")));
	}

	private String zarezerwuj(Number klientId, Number samochodId) {
		ResponseEntity<Map<String, Object>> odpowiedz = utworz(WYPOZYCZENIA, Map.of(
				"klientId", klientId, "samochodId", samochodId,
				"dataOd", DZIEN_REZERWACJI.toString(), "dataDo", PLANOWANY_ZWROT.toString()));
		// siedem dob po 100 z rabatem 10%
		assertThat(odpowiedz.getBody())
				.containsEntry("status", "REZERWACJA")
				.containsEntry("cenaPlanowana", 630.0);
		URI lokalizacja = odpowiedz.getHeaders().getLocation();
		assertThat(lokalizacja).isNotNull();
		return lokalizacja.getPath();
	}

	private ResponseEntity<Map<String, Object>> utworz(String adres, Map<String, Object> dane) {
		ResponseEntity<Map<String, Object>> odpowiedz = http.post().uri(adres)
				.contentType(MediaType.APPLICATION_JSON)
				.body(dane)
				.retrieve().toEntity(new ParameterizedTypeReference<>() { });
		assertThat(odpowiedz.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		return odpowiedz;
	}

	private Number pobierzIdentyfikator(ResponseEntity<Map<String, Object>> odpowiedz) {
		assertThat(odpowiedz.getBody()).containsKey("id");
		return (Number) odpowiedz.getBody().get("id");
	}

	private Map<String, Object> wykonajOperacje(String wypozyczenie, String nazwa) {
		return http.post().uri(wypozyczenie + "/" + nazwa)
				.retrieve().body(new ParameterizedTypeReference<>() { });
	}

	private List<Object> pobierzWolneSamochody() {
		String termin = "?od=" + DZIEN_REZERWACJI + "&do=" + PLANOWANY_ZWROT;
		return pobierzListe(WYPOZYCZENIA + "/wolne-samochody" + termin).stream()
				.map(samochod -> samochod.get("id"))
				.toList();
	}

	private void sprawdzHistorieKlienta(Number klientId) {
		assertThat(pobierzListe(WYPOZYCZENIA + "?klientId=" + klientId))
				.singleElement()
				.satisfies(wpis -> assertThat(wpis)
						.containsEntry("status", "ZAKONCZONE")
						.containsEntry("kara", 300.0));
	}

	private List<Map<String, Object>> pobierzListe(String adres) {
		return http.get().uri(adres).retrieve().body(new ParameterizedTypeReference<>() { });
	}

	private void ustawDzisiaj(LocalDate dzisiaj) {
		when(zegar.instant()).thenReturn(dzisiaj.atTime(12, 0).toInstant(ZoneOffset.UTC));
		when(zegar.getZone()).thenReturn(ZoneOffset.UTC);
	}

}
