package pl.wypozyczalnia.klienci.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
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

	private ResultActions wyslijRejestracje(String email, String numerPrawaJazdy) throws Exception {
		String dane = """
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
		return mockMvc.perform(post(SCIEZKA).contentType(MediaType.APPLICATION_JSON).content(dane));
	}

}
