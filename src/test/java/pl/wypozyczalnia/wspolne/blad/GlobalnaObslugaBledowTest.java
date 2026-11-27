package pl.wypozyczalnia.wspolne.blad;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class GlobalnaObslugaBledowTest {

	private MockMvc mockMvc;

	@BeforeEach
	void przygotuj() {
		mockMvc = MockMvcBuilders.standaloneSetup(new KontrolerTestowy())
				.setControllerAdvice(new GlobalnaObslugaBledow())
				.build();
	}

	@Test
	void niepoprawneDaneDajaKod400() throws Exception {
		mockMvc.perform(get("/niepoprawne"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Zla data"));
	}

	@Test
	void brakZasobuDajeKod404() throws Exception {
		mockMvc.perform(get("/brak"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Nie ma takiego zasobu"));
	}

	@Test
	void konfliktDajeKod409() throws Exception {
		mockMvc.perform(get("/konflikt"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Termin zajety"));
	}

	@Test
	void naruszenieRegulDajeKod422ZWszystkimiPowodami() throws Exception {
		mockMvc.perform(get("/reguly"))
				.andExpect(status().is(422))
				.andExpect(jsonPath("$.powody.length()").value(2))
				.andExpect(jsonPath("$.powody[0]").value("Za mlody"));
	}

	@Test
	void bladWalidacjiWymieniaPole() throws Exception {
		mockMvc.perform(post("/walidacja").contentType(MediaType.APPLICATION_JSON).content("{\"nazwa\":\"\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Niepoprawne dane wejsciowe"))
				.andExpect(jsonPath("$.bledy[0]").value("nazwa: nazwa jest wymagana"));
	}

	record FormularzTestowy(@NotBlank(message = "nazwa jest wymagana") String nazwa) {
	}

	@RestController
	static class KontrolerTestowy {

		@GetMapping("/niepoprawne")
		void rzucNiepoprawneDane() {
			throw new NiepoprawneDaneException("Zla data");
		}

		@GetMapping("/brak")
		void rzucBrakZasobu() {
			throw new BrakZasobuException("Nie ma takiego zasobu");
		}

		@GetMapping("/konflikt")
		void rzucKonflikt() {
			throw new KonfliktException("Termin zajety");
		}

		@GetMapping("/reguly")
		void rzucNaruszenieRegul() {
			throw new NaruszenieRegulException("Odmowa", List.of("Za mlody", "Zablokowany"));
		}

		@PostMapping("/walidacja")
		void przyjmijFormularz(@Valid @RequestBody FormularzTestowy formularz) {
		}

	}

}
