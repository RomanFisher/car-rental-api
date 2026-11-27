package pl.wypozyczalnia.flota.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static pl.wypozyczalnia.flota.model.StatusSamochodu.DOSTEPNY;
import static pl.wypozyczalnia.flota.model.StatusSamochodu.WYCOFANY;
import static pl.wypozyczalnia.flota.model.StatusSamochodu.W_SERWISIE;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;
import pl.wypozyczalnia.flota.model.StatusSamochodu;
import pl.wypozyczalnia.flota.serwis.DaneKategorii;
import pl.wypozyczalnia.flota.serwis.DaneSamochoduFloty;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(KonfiguracjaBazyTestowej.class)
class ScenariuszFlotyIT {

	private static final String KATEGORIE = "/api/kategorie";
	private static final String SAMOCHODY = "/api/samochody";
	private static final String NUMER_REJESTRACYJNY = "F5TEST01";

	@LocalServerPort
	private int port;

	@Test
	void prowadziSamochodOdRejestracjiPrzezSerwisDoWycofania() {
		RestClient http = RestClient.builder()
				.baseUrl("http://127.0.0.1:" + port)
				.requestFactory(new JdkClientHttpRequestFactory())
				.build();
		Long kategoriaId = dodajKategorie(http);
		String samochod = dodajSamochod(http, kategoriaId);
		sprawdzDostepneSamochody(http, kategoriaId, NUMER_REJESTRACYJNY);

		zmienStatus(http, samochod, W_SERWISIE);
		sprawdzDostepneSamochody(http, kategoriaId);

		zmienStatus(http, samochod, DOSTEPNY);
		sprawdzDostepneSamochody(http, kategoriaId, NUMER_REJESTRACYJNY);

		zmienStatus(http, samochod, WYCOFANY);
		sprawdzDostepneSamochody(http, kategoriaId);

		assertThatExceptionOfType(HttpClientErrorException.Conflict.class)
				.isThrownBy(() -> wyslijZmianeStatusu(http, samochod, DOSTEPNY).toBodilessEntity())
				.satisfies(wyjatek -> {
					ProblemDetail problem = wyjatek.getResponseBodyAs(ProblemDetail.class);
					assertThat(problem).isNotNull();
					assertThat(problem.getDetail()).contains("wycofanego samochodu");
				});
		sprawdzZapisanyStatus(http, samochod, WYCOFANY);
	}

	private Long dodajKategorie(RestClient http) {
		String nazwa = "Ekonomiczna F5";
		BigDecimal stawka = new BigDecimal("125.50");
		ResponseEntity<DaneKategorii> odpowiedz = http.post().uri(KATEGORIE)
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("nazwa", nazwa, "stawkaDobowa", stawka))
				.retrieve().toEntity(DaneKategorii.class);

		assertThat(odpowiedz.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		DaneKategorii kategoria = odpowiedz.getBody();
		assertThat(kategoria).isNotNull();
		assertThat(kategoria.id()).isPositive();
		assertThat(kategoria.nazwa()).isEqualTo(nazwa);
		assertThat(kategoria.stawkaDobowa()).isEqualByComparingTo(stawka);
		return kategoria.id();
	}

	private String dodajSamochod(RestClient http, Long kategoriaId) {
		ResponseEntity<DaneSamochoduFloty> odpowiedz = http.post().uri(SAMOCHODY)
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("numerRejestracyjny", " f5 test 01 ", "marka", "Toyota", "model", "Yaris",
						"rokProdukcji", 2024, "kategoriaId", kategoriaId))
				.retrieve().toEntity(DaneSamochoduFloty.class);

		assertThat(odpowiedz.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		DaneSamochoduFloty samochod = odpowiedz.getBody();
		assertThat(samochod).isNotNull();
		assertThat(samochod.id()).isPositive();
		assertThat(samochod.kategoriaId()).isEqualTo(kategoriaId);
		assertThat(samochod.numerRejestracyjny()).isEqualTo(NUMER_REJESTRACYJNY);
		assertThat(samochod.status()).isEqualTo(DOSTEPNY);
		URI lokalizacja = odpowiedz.getHeaders().getLocation();
		assertThat(lokalizacja).isNotNull();
		assertThat(lokalizacja.getPath()).isEqualTo(SAMOCHODY + "/" + samochod.id());
		return lokalizacja.getPath();
	}

	private void zmienStatus(RestClient http, String samochod, StatusSamochodu status) {
		ResponseEntity<DaneSamochoduFloty> odpowiedz =
				wyslijZmianeStatusu(http, samochod, status).toEntity(DaneSamochoduFloty.class);
		assertThat(odpowiedz.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(odpowiedz.getBody()).isNotNull();
		assertThat(odpowiedz.getBody().status()).isEqualTo(status);
		sprawdzZapisanyStatus(http, samochod, status);
	}

	private RestClient.ResponseSpec wyslijZmianeStatusu(RestClient http, String samochod, StatusSamochodu status) {
		return http.patch().uri(samochod + "/status")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("status", status.name()))
				.retrieve();
	}

	private void sprawdzZapisanyStatus(RestClient http, String samochod, StatusSamochodu status) {
		ResponseEntity<DaneSamochoduFloty> odpowiedz =
				http.get().uri(samochod).retrieve().toEntity(DaneSamochoduFloty.class);
		assertThat(odpowiedz.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(odpowiedz.getBody()).isNotNull();
		assertThat(odpowiedz.getBody().status()).isEqualTo(status);
	}

	private void sprawdzDostepneSamochody(RestClient http, Long kategoriaId, String... numery) {
		ResponseEntity<List<DaneSamochoduFloty>> odpowiedz = http.get()
				.uri(SAMOCHODY + "?kategoriaId={id}&status=DOSTEPNY", kategoriaId)
				.retrieve().toEntity(new ParameterizedTypeReference<>() {});
		assertThat(odpowiedz.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(odpowiedz.getBody())
				.extracting(DaneSamochoduFloty::numerRejestracyjny)
				.containsExactly(numery);
	}
}
