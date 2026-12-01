package pl.wypozyczalnia.wypozyczenia.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;

// Zegar jest atrapa, zeby test mogl przesunac "dzisiaj" i zwrocic samochod po terminie.
@SpringBootTest
@AutoConfigureMockMvc
@Import(KonfiguracjaBazyTestowej.class)
@Transactional
class ObslugaWypozyczeniaControllerIT {

	private static final String SCIEZKA = "/api/wypozyczenia";
	private static final LocalDate OD = LocalDate.of(2029, 5, 10);

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@MockitoBean
	private Clock zegar;

	private Integer samochodId;
	private Integer klientId;

	@BeforeEach
	void dodajSamochodIKlienta() throws Exception {
		ustawDzisiaj(OD);
		Integer kategoriaId = utworz("/api/kategorie", """
				{"nazwa":"Obsluga W4","stawkaDobowa":100}
				""");
		samochodId = utworz("/api/samochody", """
				{"numerRejestracyjny":"W4TEST1","marka":"Toyota","model":"Yaris",
				"rokProdukcji":2024,"kategoriaId":%d}
				""".formatted(kategoriaId));
		klientId = utworz("/api/klienci", """
				{"imie":"Ada","nazwisko":"Przykladowa","email":"w4@example.test",
				"dataUrodzenia":"1995-04-12","numerPrawaJazdy":"TEST-W4-001",
				"prawoJazdyOd":"2015-06-10","prawoJazdyWazneDo":"2099-06-10"}
				""");
	}

	@Test
	void spoznionyZwrotNaliczaKareIZwalniaSamochod() throws Exception {
		Integer id = zarezerwuj(OD, OD.plusDays(3));
		wykonajOperacje(id, "wydanie").andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("WYDANE"));

		ustawDzisiaj(OD.plusDays(5));
		wykonajOperacje(id, "zwrot")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ZAKONCZONE"))
				.andExpect(jsonPath("$.dataZwrotu").value(OD.plusDays(5).toString()))
				.andExpect(jsonPath("$.kara").value(300.0));

		mvc.perform(get(SCIEZKA + "/{id}", id))
				.andExpect(jsonPath("$.status").value("ZAKONCZONE"))
				.andExpect(jsonPath("$.kara").value(300.0));
		zarezerwuj(OD.plusDays(5), OD.plusDays(7));
	}

	@Test
	void niezwroconySamochodNieMozeBycWydanyNastepnemuKlientowi() throws Exception {
		Integer pierwsze = zarezerwuj(OD, OD.plusDays(2));
		Integer drugie = zarezerwuj(OD.plusDays(2), OD.plusDays(4));
		wykonajOperacje(pierwsze, "wydanie").andExpect(status().isOk());

		ustawDzisiaj(OD.plusDays(2));

		wykonajOperacje(drugie, "wydanie").andExpect(status().isConflict());
		wykonajOperacje(pierwsze, "zwrot").andExpect(status().isOk()).andExpect(jsonPath("$.kara").value(0.0));
		wykonajOperacje(drugie, "wydanie").andExpect(status().isOk());
	}

	@Test
	void anulowanaRezerwacjaZwalniaTerminINieDaSieJejWydac() throws Exception {
		Integer id = zarezerwuj(OD, OD.plusDays(2));

		wykonajOperacje(id, "anulowanie")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ANULOWANE"));

		wykonajOperacje(id, "wydanie").andExpect(status().isConflict());
		zarezerwuj(OD, OD.plusDays(2));
	}

	@Test
	void listaKlientaZawieraJegoWypozyczeniaWKolejnosciZapisu() throws Exception {
		Integer pierwsze = zarezerwuj(OD, OD.plusDays(2));
		Integer drugie = zarezerwuj(OD.plusDays(10), OD.plusDays(12));
		// zmieniony wiersz baza bez ORDER BY zwrocilaby na koncu
		jdbcTemplate.update("UPDATE wypozyczenia.wypozyczenie SET kara = 1 WHERE id = ?", pierwsze);

		mvc.perform(get(SCIEZKA).param("klientId", klientId.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].id").value(pierwsze))
				.andExpect(jsonPath("$[1].id").value(drugie));
		mvc.perform(get(SCIEZKA).param("klientId", String.valueOf(Integer.MAX_VALUE)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}

	@ParameterizedTest
	@ValueSource(strings = {"wydanie", "zwrot", "anulowanie"})
	void nieznaneWypozyczenieDaje404(String nazwa) throws Exception {
		wykonajOperacje(Integer.MAX_VALUE, nazwa).andExpect(status().isNotFound());
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "?klientId=abc"})
	void listaBezPoprawnegoKlientaDaje400(String parametry) throws Exception {
		mvc.perform(get(SCIEZKA + parametry)).andExpect(status().isBadRequest());
	}

	private void ustawDzisiaj(LocalDate dzisiaj) {
		when(zegar.instant()).thenReturn(dzisiaj.atTime(12, 0).toInstant(ZoneOffset.UTC));
		when(zegar.getZone()).thenReturn(ZoneOffset.UTC);
	}

	private Integer zarezerwuj(LocalDate od, LocalDate dataDo) throws Exception {
		return utworz(SCIEZKA, """
				{"klientId":%d,"samochodId":%d,"dataOd":"%s","dataDo":"%s"}
				""".formatted(klientId, samochodId, od, dataDo));
	}

	private ResultActions wykonajOperacje(Integer id, String nazwa) throws Exception {
		return mvc.perform(post(SCIEZKA + "/{id}/" + nazwa, id));
	}

	private Integer utworz(String adres, String dane) throws Exception {
		String odpowiedz = mvc.perform(post(adres).contentType(MediaType.APPLICATION_JSON).content(dane))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(odpowiedz, "$.id");
	}

}
