package pl.wypozyczalnia.klienci.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;
import pl.wypozyczalnia.klienci.serwis.DaneKlienta;
import pl.wypozyczalnia.klienci.serwis.DaneRejestracjiKlienta;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(KonfiguracjaBazyTestowej.class)
class ScenariuszKlientaIT {

	private static final String KLIENCI = "/api/klienci";
	private static final LocalDate POCZATEK = LocalDate.of(2029, 5, 10);
	private static final LocalDate ZWROT = POCZATEK.plusDays(2);

	@LocalServerPort
	private int port;

	@Test
	void blokadaOdbieraUprawnieniaZarejestrowanemuKlientowi() {
		RestClient http = RestClient.builder()
				.baseUrl("http://127.0.0.1:" + port)
				.requestFactory(new JdkClientHttpRequestFactory())
				.build();
		String klient = zarejestruj(http);

		UprawnieniaKlienta przedBlokada = sprawdzUprawnienia(http, klient);
		assertThat(przedBlokada.mozeWynajac()).isTrue();
		assertThat(przedBlokada.powodyOdmowy()).isEmpty();

		ResponseEntity<DaneKlienta> blokada = http.patch()
				.uri(klient + "/blokada")
				.contentType(MediaType.APPLICATION_JSON)
				.body(new DaneBlokadyKlienta(true))
				.retrieve().toEntity(DaneKlienta.class);
		assertThat(blokada.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(blokada.getBody()).isNotNull();
		assertThat(blokada.getBody().zablokowany()).isTrue();

		UprawnieniaKlienta poBlokadzie = sprawdzUprawnienia(http, klient);
		assertThat(poBlokadzie.mozeWynajac()).isFalse();
		assertThat(poBlokadzie.powodyOdmowy()).containsExactly("Klient jest zablokowany.");
	}

	private String zarejestruj(RestClient http) {
		DaneRejestracjiKlienta dane = new DaneRejestracjiKlienta("Ada", "Przykladowa",
				"scenariusz@example.test", LocalDate.of(1995, 4, 12), "TEST-K5-001",
				LocalDate.of(2015, 6, 10), ZWROT);
		ResponseEntity<DaneKlienta> odpowiedz = http.post()
				.uri(KLIENCI)
				.contentType(MediaType.APPLICATION_JSON)
				.body(dane)
				.retrieve().toEntity(DaneKlienta.class);
		assertThat(odpowiedz.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		URI lokalizacja = odpowiedz.getHeaders().getLocation();
		assertThat(lokalizacja).isNotNull();
		assertThat(odpowiedz.getBody()).isNotNull();
		assertThat(lokalizacja.getPath()).isEqualTo(KLIENCI + "/" + odpowiedz.getBody().id());
		return lokalizacja.getPath();
	}

	private UprawnieniaKlienta sprawdzUprawnienia(RestClient http, String klient) {
		ResponseEntity<UprawnieniaKlienta> odpowiedz = http.get()
				.uri(klient + "/uprawnienia?od={od}&do={do}", POCZATEK, ZWROT)
				.retrieve().toEntity(UprawnieniaKlienta.class);
		assertThat(odpowiedz.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(odpowiedz.getBody()).isNotNull();
		return odpowiedz.getBody();
	}

}
