package pl.wypozyczalnia.flota.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;

@SpringBootTest
@AutoConfigureMockMvc
@Import(KonfiguracjaBazyTestowej.class)
class KategoriaControllerIT {

	private static final String SCIEZKA = "/api/kategorie";

	@Autowired
	private MockMvc mvc;

	@Test
	void dodajeKategorieIZwracaJaNaLiscie() throws Exception {
		dodaj("""
				{"nazwa":"Ekonomiczna F2","stawkaDobowa":120.50}
				""")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.nazwa").value("Ekonomiczna F2"))
				.andExpect(jsonPath("$.stawkaDobowa").value(120.5));

		mvc.perform(get(SCIEZKA))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.nazwa == 'Ekonomiczna F2')]").isNotEmpty());
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"{\"nazwa\":\" \",\"stawkaDobowa\":100}",
		"{\"nazwa\":\"Kategoria\"}",
		"{\"nazwa\":\"Kategoria\",\"stawkaDobowa\":0}",
		"{\"nazwa\":\"Kategoria\",\"stawkaDobowa\":0.001}",
		"{\"nazwa\":\"Kategoria\",\"stawkaDobowa\":100000000}"
	})
	void odrzucaNiepoprawneDane(String dane) throws Exception {
		dodaj(dane)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.bledy").isNotEmpty());
	}

	@Test
	void odrzucaZbytDlugaNazwe() throws Exception {
		String nazwa = "a".repeat(101);

		dodaj("""
				{"nazwa":"%s","stawkaDobowa":100}
				""".formatted(nazwa))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.bledy").isNotEmpty());
	}

	@Test
	void akceptujeNazweOMaksymalnejDlugosciPoUsunieciuSpacji() throws Exception {
		String nazwa = "a".repeat(100);

		dodaj("""
				{"nazwa":" %s ","stawkaDobowa":100}
				""".formatted(nazwa))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nazwa").value(nazwa));
	}

	@Test
	void zwracaKonfliktDlaPowtorzonejNazwy() throws Exception {
		dodaj("""
				{"nazwa":"Premium F2","stawkaDobowa":190}
				""").andExpect(status().isCreated());

		dodaj("""
				{"nazwa":" Premium F2 ","stawkaDobowa":220}
				""")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Kategoria o tej nazwie juz istnieje."));
	}

	@Test
	void dokumentujeDodawanieIListeKategorii() throws Exception {
		String operacje = "$.paths['/api/kategorie']";
		String json = ".content['application/json'].schema";

		mvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath(operacje + ".post.responses['201']" + json + "['$ref']")
						.value("#/components/schemas/DaneKategorii"))
				.andExpect(jsonPath(operacje + ".get.responses['200']" + json + ".items['$ref']")
						.value("#/components/schemas/DaneKategorii"))
				.andExpect(jsonPath("$.components.schemas.DaneNowejKategorii.properties.nazwa.example")
						.value("Ekonomiczna"));
	}

	private ResultActions dodaj(String dane) throws Exception {
		return mvc.perform(post(SCIEZKA).contentType(MediaType.APPLICATION_JSON).content(dane));
	}
}
