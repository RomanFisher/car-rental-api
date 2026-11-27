package pl.wypozyczalnia.flota.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;
import pl.wypozyczalnia.flota.model.Kategoria;
import pl.wypozyczalnia.flota.repozytorium.KategoriaRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Import(KonfiguracjaBazyTestowej.class)
@Transactional
class SamochodControllerIT {

	private static final String SCIEZKA = "/api/samochody";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private KategoriaRepository kategorie;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private EntityManager entityManager;

	@Test
	void dodajeSamochodIPobieraGoPrzezLocation() throws Exception {
		Long kategoriaId = dodajKategorie("Ekonomiczna F3");
		String lokalizacja = dodaj(" lu 12345 ", kategoriaId)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.numerRejestracyjny").value("LU12345"))
				.andExpect(jsonPath("$.status").value("DOSTEPNY"))
				.andReturn().getResponse().getHeader(HttpHeaders.LOCATION);

		assertThat(lokalizacja).startsWith(SCIEZKA + "/");
		mvc.perform(get(lokalizacja))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.numerRejestracyjny").value("LU12345"))
				.andExpect(jsonPath("$.marka").value("Toyota"))
				.andExpect(jsonPath("$.model").value("Yaris"))
				.andExpect(jsonPath("$.rokProdukcji").value(1990))
				.andExpect(jsonPath("$.kategoriaId").value(kategoriaId.intValue()))
				.andExpect(jsonPath("$.status").value("DOSTEPNY"));
	}

	@Test
	void odrzucaNumerZlozonyTylkoZeSpacjiILimitSprawdzaPoNormalizacji() throws Exception {
		Long kategoriaId = dodajKategorie("Limity F3");

		dodaj("   ", kategoriaId)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.bledy").isNotEmpty());
		dodaj("a".repeat(21), kategoriaId)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.bledy").isNotEmpty());
		dodaj(" " + "a".repeat(20) + " ", kategoriaId)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.numerRejestracyjny").value("A".repeat(20)));
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', textBlock = """
			marka        | " "
			model        | " "
			rokProdukcji | null
			kategoriaId  | null
			kategoriaId  | 0
			kategoriaId  | -1
			""")
	void odrzucaNiepoprawnePole(String pole, String wartosc) throws Exception {
		odrzucaPole(pole, wartosc);
	}

	@ParameterizedTest
	@ValueSource(strings = {"marka", "model"})
	void odrzucaZbytDlugiePole(String pole) throws Exception {
		odrzucaPole(pole, "\"" + "a".repeat(101) + "\"");
	}

	@Test
	void zwracaKonfliktPoNormalizacjiNumeru() throws Exception {
		Long kategoriaId = dodajKategorie("Duplikat F3");
		dodaj("LU12345", kategoriaId).andExpect(status().isCreated());

		dodaj(" lu 12345 ", kategoriaId)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail")
						.value("Samochod o tym numerze rejestracyjnym juz istnieje."));
	}

	@Test
	void zwracaBrakKategorii() throws Exception {
		dodaj("LU12345", Long.MAX_VALUE).andExpect(status().isNotFound());
	}

	@Test
	void zwracaBrakSamochodu() throws Exception {
		mvc.perform(get(SCIEZKA + "/{id}", Long.MAX_VALUE)).andExpect(status().isNotFound());
	}

	@Test
	void filtrujeSamochodyPoKategoriiIStatusie() throws Exception {
		Long ekonomiczna = dodajKategorie("Filtry ekonomiczna F3");
		Long premium = dodajKategorie("Filtry premium F3");
		dodaj("LU12345", ekonomiczna).andExpect(status().isCreated());
		dodaj("LU54321", premium).andExpect(status().isCreated());

		mvc.perform(get(SCIEZKA))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.numerRejestracyjny == 'LU54321')]").isNotEmpty());
		mvc.perform(get(SCIEZKA).param("kategoriaId", ekonomiczna.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].numerRejestracyjny").value("LU12345"));
		mvc.perform(get(SCIEZKA).param("status", "DOSTEPNY"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.numerRejestracyjny == 'LU54321')]").isNotEmpty());
		mvc.perform(get(SCIEZKA).param("kategoriaId", ekonomiczna.toString()).param("status", "DOSTEPNY"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].numerRejestracyjny").value("LU12345"));
		mvc.perform(get(SCIEZKA).param("kategoriaId", ekonomiczna.toString()).param("status", "W_SERWISIE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void filtrPoStatusiePomijaInneStatusy() throws Exception {
		Long kategoriaId = dodajKategorie("Statusy F3");
		dodaj("LU12345", kategoriaId).andExpect(status().isCreated());
		dodaj("LU54321", kategoriaId).andExpect(status().isCreated());
		jdbcTemplate.update("UPDATE flota.samochod SET status = ? WHERE numer_rejestracyjny = ?",
				"W_SERWISIE", "LU54321");

		mvc.perform(get(SCIEZKA).param("status", "W_SERWISIE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.numerRejestracyjny == 'LU54321')]").isNotEmpty())
				.andExpect(jsonPath("$[?(@.numerRejestracyjny == 'LU12345')]").isEmpty());
	}

	@Test
	void zwracaSamochodyUporzadkowanePoIdentyfikatorze() throws Exception {
		Long kategoriaId = dodajKategorie("Kolejnosc F3");
		dodaj("LU54321", kategoriaId).andExpect(status().isCreated());
		dodaj("LU12345", kategoriaId).andExpect(status().isCreated());
		// Aktualizacja tworzy nowa wersje pierwszego wiersza na koncu tabeli.
		jdbcTemplate.update("UPDATE flota.samochod SET marka = ? WHERE numer_rejestracyjny = ?",
				"Mazda", "LU54321");

		sprawdzKolejnosc(get(SCIEZKA));
		sprawdzKolejnosc(get(SCIEZKA).param("kategoriaId", kategoriaId.toString()));
		sprawdzKolejnosc(get(SCIEZKA).param("status", "DOSTEPNY"));
		sprawdzKolejnosc(get(SCIEZKA).param("kategoriaId", kategoriaId.toString()).param("status", "DOSTEPNY"));
	}

	@Test
	void odrzucaNieznanyStatusFiltra() throws Exception {
		mvc.perform(get(SCIEZKA).param("status", "NIEZNANY")).andExpect(status().isBadRequest());
	}

	@Test
	void zmieniaStatusIZapisujeGoWBazie() throws Exception {
		String lokalizacja = dodaj("F4-HTTP-01", dodajKategorie("Zmiana statusu F4"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getHeader(HttpHeaders.LOCATION);

		ustawStatus(lokalizacja, "W_SERWISIE")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("W_SERWISIE"));
		entityManager.flush();
		entityManager.clear();

		mvc.perform(get(lokalizacja))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("W_SERWISIE"));
	}

	@Test
	void zwracaKonfliktDlaZmianyStatusuWycofanegoSamochodu() throws Exception {
		String lokalizacja = dodaj("F4-HTTP-02", dodajKategorie("Wycofany F4"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getHeader(HttpHeaders.LOCATION);

		ustawStatus(lokalizacja, "WYCOFANY").andExpect(status().isOk());
		ustawStatus(lokalizacja, "WYCOFANY").andExpect(status().isOk());
		ustawStatus(lokalizacja, "DOSTEPNY")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail")
						.value("Nie mozna zmienic statusu wycofanego samochodu."));
	}

	@Test
	void zwracaBrakSamochoduPrzyZmianieStatusu() throws Exception {
		ustawStatus(SCIEZKA + "/" + Long.MAX_VALUE, "W_SERWISIE").andExpect(status().isNotFound());
	}

	@ParameterizedTest
	@ValueSource(strings = {"{}", "{\"status\":\"NIEZNANY\"}"})
	void odrzucaNiepoprawnyStatus(String dane) throws Exception {
		mvc.perform(patch(SCIEZKA + "/{id}/status", Long.MAX_VALUE)
				.contentType(MediaType.APPLICATION_JSON).content(dane))
				.andExpect(status().isBadRequest());
	}

	private ResultActions ustawStatus(String lokalizacja, String status) throws Exception {
		return mvc.perform(patch(lokalizacja + "/status").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"status":"%s"}
						""".formatted(status)));
	}

	@Test
	void dokumentujeLocationFiltryIBladZmianyStatusu() throws Exception {
		String lista = "$.paths['/api/samochody']";
		String zmiana = "$.paths['/api/samochody/{id}/status'].patch";
		String problem = zmiana + ".responses['409'].content['application/problem+json']";

		mvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath(lista + ".post.responses['201'].headers.Location.schema.example")
						.value("/api/samochody/1"))
				.andExpect(jsonPath(lista + ".get.parameters[?(@.name == 'kategoriaId')]").isNotEmpty())
				.andExpect(jsonPath(lista + ".get.parameters[?(@.name == 'status')]").isNotEmpty())
				.andExpect(jsonPath(problem + ".schema['$ref']")
						.value("#/components/schemas/ProblemDetail"))
				.andExpect(jsonPath(problem + ".examples['Samochod wycofany'].value.status")
						.value(409));
	}

	private void sprawdzKolejnosc(MockHttpServletRequestBuilder zapytanie) throws Exception {
		mvc.perform(zapytanie)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].numerRejestracyjny").value("LU54321"))
				.andExpect(jsonPath("$[1].numerRejestracyjny").value("LU12345"));
	}

	private void odrzucaPole(String pole, String wartosc) throws Exception {
		Long kategoriaId = dodajKategorie("Walidacja F3");
		String poprawne = """
				{"numerRejestracyjny":"LU12345","marka":"Toyota","model":"Yaris",
				"rokProdukcji":1990,"kategoriaId":%s}
				""".formatted(kategoriaId);
		String klucz = "\"" + pole + "\":";
		String dane = poprawne.replaceFirst(klucz + "[^,}]+", klucz + wartosc);

		mvc.perform(post(SCIEZKA).contentType(MediaType.APPLICATION_JSON).content(dane))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.bledy[0]").value(startsWith(pole + ":")));
	}

	private Long dodajKategorie(String nazwa) {
		return kategorie.saveAndFlush(new Kategoria(nazwa, BigDecimal.TEN)).getId();
	}

	private ResultActions dodaj(String numer, Long kategoriaId) throws Exception {
		String dane = """
				{
				  "numerRejestracyjny": "%s",
				  "marka": "  Toyota  ",
				  "model": "  Yaris  ",
				  "rokProdukcji": 1990,
				  "kategoriaId": %s
				}
				""".formatted(numer, kategoriaId);
		return mvc.perform(post(SCIEZKA).contentType(MediaType.APPLICATION_JSON).content(dane));
	}
}
