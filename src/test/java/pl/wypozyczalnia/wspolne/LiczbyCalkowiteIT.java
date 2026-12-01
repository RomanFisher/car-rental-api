package pl.wypozyczalnia.wspolne;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;

// Bez tego ustawienia 2024.7 byloby po cichu odczytane jako 2024.
@SpringBootTest
@AutoConfigureMockMvc
@Import(KonfiguracjaBazyTestowej.class)
class LiczbyCalkowiteIT {

	@Autowired
	private MockMvc mvc;

	@Test
	void ulamkowyRokProdukcjiJestOdrzucany() throws Exception {
		String samochod = """
				{"numerRejestracyjny":"D3TEST","marka":"Toyota","model":"Yaris",
				"rokProdukcji":2024.7,"kategoriaId":1}
				""";

		wyslij("/api/samochody", samochod).andExpect(sprawdzNieczytelneZapytanie());
	}

	@Test
	void ulamkowyIdentyfikatorJestOdrzucany() throws Exception {
		String rezerwacja = """
				{"klientId":1.5,"samochodId":1,"dataOd":"2029-05-10","dataDo":"2029-05-12"}
				""";

		wyslij("/api/wypozyczenia", rezerwacja).andExpect(sprawdzNieczytelneZapytanie());
	}

	private ResultActions wyslij(String adres, String dane) throws Exception {
		return mvc.perform(post(adres).contentType(MediaType.APPLICATION_JSON).content(dane))
				.andExpect(status().isBadRequest());
	}

	private ResultMatcher sprawdzNieczytelneZapytanie() {
		return jsonPath("$.detail").value("Failed to read request");
	}

}
