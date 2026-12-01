package pl.wypozyczalnia.klienci.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;

@SpringBootTest
@AutoConfigureMockMvc
@Import(KonfiguracjaBazyTestowej.class)
class KlientControllerIT {

	private static final String SCIEZKA = "/api/klienci";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void rejestrujeKlientaIPobieraZZapisanegoAdresu() throws Exception {
		String lokalizacja = wyslijRejestracje(" ADA@EXAMPLE.TEST ", " test-001 ")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("ada@example.test"))
				.andExpect(jsonPath("$.numerPrawaJazdy").value("TEST-001"))
				.andReturn().getResponse().getHeader(HttpHeaders.LOCATION);

		assertThat(lokalizacja).startsWith(SCIEZKA + "/");
		mockMvc.perform(get(lokalizacja))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.imie").value("Ada"))
				.andExpect(jsonPath("$.email").value("ada@example.test"))
				.andExpect(jsonPath("$.zablokowany").value(false));
	}

	@Test
	void odrzucaNiepoprawnyEmail() throws Exception {
		wyslijRejestracje("niepoprawny-email", "TEST-002")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.bledy").isArray());
	}

	@Test
	void zwracaKonfliktDlaPowtorzonegoEmaila() throws Exception {
		wyslijRejestracje("duplikat-email@example.test", "TEST-003").andExpect(status().isCreated());

		wyslijRejestracje(" DUPLIKAT-EMAIL@example.test ", "TEST-004")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Klient z tym adresem email juz istnieje."));
	}

	@Test
	void zwracaKonfliktDlaPowtorzonegoNumeruPrawaJazdy() throws Exception {
		wyslijRejestracje("pierwszy@example.test", "TEST-005").andExpect(status().isCreated());

		wyslijRejestracje("drugi@example.test", " test-005 ")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail")
						.value("Klient z tym numerem prawa jazdy juz istnieje."));
	}

	@Test
	void zwracaBrakNieistniejacegoKlienta() throws Exception {
		mockMvc.perform(get(SCIEZKA + "/{id}", Long.MAX_VALUE))
				.andExpect(status().isNotFound());
	}

	@Test
	void dokumentujeBledyJakoProblemDetail() throws Exception {
		String odpowiedziRejestracji = "$.paths['/api/klienci'].post.responses";
		String odpowiedziOdczytu = "$.paths['/api/klienci/{id}'].get.responses";
		String schematBledu = ".content['application/problem+json'].schema['$ref']";
		String problemDetail = "#/components/schemas/ProblemDetail";

		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath(odpowiedziRejestracji + "['400']" + schematBledu)
						.value(problemDetail))
				.andExpect(jsonPath(odpowiedziRejestracji + "['409']" + schematBledu)
						.value(problemDetail))
				.andExpect(jsonPath(odpowiedziOdczytu + "['404']" + schematBledu).value(problemDetail));
	}

	@Test
	void weryfikujeKlientaIZwracaWszystkiePowodyOdmowy() throws Exception {
		String klient = zarejestruj("uprawnienia@example.test", "TEST-006");

		sprawdzUprawnienia(klient, "2029-01-01", "2030-06-10")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.mozeWynajac").value(true))
				.andExpect(jsonPath("$.powodyOdmowy").isEmpty());

		sprawdzUprawnienia(klient, "2029-01-01", "2030-06-11")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.mozeWynajac").value(false))
				.andExpect(jsonPath("$.powodyOdmowy.length()").value(1));

		ustawBlokade(klient, true)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.zablokowany").value(true));

		sprawdzUprawnienia(klient, "2029-01-01", "2030-06-11")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.powodyOdmowy.length()").value(2));

		ustawBlokade(klient, false)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.zablokowany").value(false));
	}

	@Test
	void odrzucaNiepoprawnyTerminIBrakKlienta() throws Exception {
		String nieistniejacy = SCIEZKA + "/" + Long.MAX_VALUE;
		sprawdzUprawnienia(nieistniejacy, "2030-06-11", "2030-06-10").andExpect(status().isBadRequest());
		sprawdzUprawnienia(nieistniejacy, "bledna-data", "2030-06-10").andExpect(status().isBadRequest());
		sprawdzUprawnienia(nieistniejacy, "2030-06-09", "2030-06-10").andExpect(status().isNotFound());
		ustawBlokade(nieistniejacy, true).andExpect(status().isNotFound());
	}

	@Test
	void edytujeDaneZachowujacBlokade() throws Exception {
		String klient = zarejestruj("przed@example.test", "TEST-007");
		ustawBlokade(klient, true).andExpect(status().isOk());

		edytuj(klient, " PO@EXAMPLE.TEST ", " test-007 ")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("po@example.test"))
				.andExpect(jsonPath("$.zablokowany").value(true));
		mockMvc.perform(get(klient))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("po@example.test"));
	}

	@Test
	void odrzucaNiepoprawnaEdycjeBrakKlientaIKonflikty() throws Exception {
		String klient = zarejestruj("edycja@example.test", "TEST-008");
		zarejestruj("zajety@example.test", "TEST-009");

		edytuj(klient, "bledny-email", "TEST-008").andExpect(status().isBadRequest());
		edytuj(SCIEZKA + "/" + Long.MAX_VALUE, "edycja@example.test", "TEST-008")
				.andExpect(status().isNotFound());
		edytuj(klient, "zajety@example.test", "TEST-008").andExpect(status().isConflict());
		edytuj(klient, "edycja@example.test", "TEST-009").andExpect(status().isConflict());

		mockMvc.perform(get(klient))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("edycja@example.test"))
				.andExpect(jsonPath("$.numerPrawaJazdy").value("TEST-008"));
	}

	@Test
	void wyszukujePoPelnychNazwiskachBezWzgleduNaWielkoscLiter() throws Exception {
		zarejestruj("wyszukiwanie@example.test", "TEST-010");
		mockMvc.perform(get(SCIEZKA).param("nazwisko", " PRZYKLADOWA "))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.email == 'wyszukiwanie@example.test')]").isNotEmpty());
		mockMvc.perform(get(SCIEZKA).param("nazwisko", "Przyklad"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
		mockMvc.perform(get(SCIEZKA).param("nazwisko", " ")).andExpect(status().isBadRequest());
	}

	@Test
	void edycjaSprawdzaDatyTakJakRejestracja() throws Exception {
		String klient = zarejestruj("daty@example.test", "TEST-011");
		String bledneDane = utworzDaneKlienta("daty@example.test", "TEST-011")
				.replace("2030-06-10", "2015-06-09");

		mockMvc.perform(put(klient).contentType(MediaType.APPLICATION_JSON).content(bledneDane))
				.andExpect(status().isBadRequest());
		mockMvc.perform(get(klient))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.prawoJazdyWazneDo").value("2030-06-10"));
	}

	@Test
	void odrzucaZwrotWDniuRozpoczecia() throws Exception {
		String klient = zarejestruj("termin@example.test", "TEST-012");

		sprawdzUprawnienia(klient, "2029-01-01", "2029-01-01").andExpect(status().isBadRequest());
	}

	@ParameterizedTest
	@CsvSource({
			"-999999999-01-01, 2030-06-10",
			"1995-04-12, +999999999-01-01"
	})
	void dataSpozaZakresuBazyDaje400(String dataUrodzenia, String waznosc) throws Exception {
		mockMvc.perform(post(SCIEZKA).contentType(MediaType.APPLICATION_JSON).content("""
				{"imie":"Ada","nazwisko":"Przykladowa","email":"zakres@example.test",
				"dataUrodzenia":"%s","numerPrawaJazdy":"TEST-ZAKRES",
				"prawoJazdyOd":"2015-06-10","prawoJazdyWazneDo":"%s"}
				""".formatted(dataUrodzenia, waznosc)))
				.andExpect(status().isBadRequest());
	}

	private ResultActions sprawdzUprawnienia(String klient, String dataOd, String dataDo) throws Exception {
		return mockMvc.perform(get(klient + "/uprawnienia").param("od", dataOd).param("do", dataDo));
	}

	private ResultActions ustawBlokade(String klient, boolean zablokowany) throws Exception {
		return mockMvc.perform(patch(klient + "/blokada")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"zablokowany\": %s}".formatted(zablokowany)));
	}

	private ResultActions edytuj(String klient, String email, String numerPrawaJazdy) throws Exception {
		return mockMvc.perform(put(klient).contentType(MediaType.APPLICATION_JSON)
				.content(utworzDaneKlienta(email, numerPrawaJazdy)));
	}

	private String zarejestruj(String email, String numerPrawaJazdy) throws Exception {
		return wyslijRejestracje(email, numerPrawaJazdy)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getHeader(HttpHeaders.LOCATION);
	}

	private ResultActions wyslijRejestracje(String email, String numerPrawaJazdy) throws Exception {
		return mockMvc.perform(post(SCIEZKA).contentType(MediaType.APPLICATION_JSON)
				.content(utworzDaneKlienta(email, numerPrawaJazdy)));
	}

	private String utworzDaneKlienta(String email, String numerPrawaJazdy) {
		return """
				{
				  "imie": "Ada",
				  "nazwisko": "Przykladowa",
				  "email": "%s",
				  "dataUrodzenia": "1995-04-12",
				  "numerPrawaJazdy": "%s",
				  "prawoJazdyOd": "2015-06-10",
				  "prawoJazdyWazneDo": "2030-06-10"
				}
				""".formatted(email, numerPrawaJazdy);
	}

}
