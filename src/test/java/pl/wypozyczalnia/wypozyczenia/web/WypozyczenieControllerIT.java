package pl.wypozyczalnia.wypozyczenia.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;

// Dane floty i klientow powstaja przez ich endpointy, bez siegania do klas tych modulow.
@SpringBootTest
@AutoConfigureMockMvc
@Import(KonfiguracjaBazyTestowej.class)
@Transactional
class WypozyczenieControllerIT {

	private static final String SCIEZKA = "/api/wypozyczenia";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private Clock zegar;

	private Integer samochodId;
	private Integer klientId;
	private LocalDate od;

	@BeforeEach
	void dodajSamochodIKlienta() throws Exception {
		od = LocalDate.now(zegar).plusDays(10);
		Integer kategoriaId = utworz("/api/kategorie", """
				{"nazwa":"Rezerwacje W3","stawkaDobowa":100}
				""");
		samochodId = utworz("/api/samochody", """
				{"numerRejestracyjny":"W3TEST1","marka":"Toyota","model":"Yaris",
				"rokProdukcji":2024,"kategoriaId":%d}
				""".formatted(kategoriaId));
		klientId = utworz("/api/klienci", """
				{"imie":"Ada","nazwisko":"Przykladowa","email":"w3@example.test",
				"dataUrodzenia":"1995-04-12","numerPrawaJazdy":"TEST-W3-001",
				"prawoJazdyOd":"2015-06-10","prawoJazdyWazneDo":"2099-06-10"}
				""");
	}

	@Test
	void rezerwujeSamochodZRabatemIUdostepniaRezerwacjePodLocation() throws Exception {
		String adres = zarezerwuj(klientId, samochodId, od, od.plusDays(7))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getHeader(HttpHeaders.LOCATION);

		mvc.perform(get(adres))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("REZERWACJA"))
				.andExpect(jsonPath("$.samochodId").value(samochodId))
				.andExpect(jsonPath("$.klientId").value(klientId))
				.andExpect(jsonPath("$.cenaPlanowana").value(630.0))
				.andExpect(jsonPath("$.kara").value(0.0));
	}

	@Test
	void zarezerwowanySamochodNieJestWolnyWNakladajacymSieTerminie() throws Exception {
		czyWolny(od, od.plusDays(3)).andExpect(jsonPath("$[?(@.id == %d)]", samochodId).isNotEmpty());
		zarezerwuj(klientId, samochodId, od, od.plusDays(3)).andExpect(status().isCreated());

		czyWolny(od.plusDays(1), od.plusDays(2))
				.andExpect(jsonPath("$[?(@.id == %d)]", samochodId).isEmpty());
		zarezerwuj(klientId, samochodId, od.plusDays(2), od.plusDays(5))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Samochod jest juz zajety w tym terminie."));
	}

	@Test
	void wDniuZwrotuMoznaZarezerwowacSamochodPonownie() throws Exception {
		zarezerwuj(klientId, samochodId, od, od.plusDays(3)).andExpect(status().isCreated());

		zarezerwuj(klientId, samochodId, od.plusDays(3), od.plusDays(5)).andExpect(status().isCreated());
	}

	@Test
	void zablokowanyKlientDostaje422ZPowodami() throws Exception {
		mvc.perform(patch("/api/klienci/{id}/blokada", klientId)
				.contentType(MediaType.APPLICATION_JSON).content("{\"zablokowany\":true}"))
				.andExpect(status().isOk());

		zarezerwuj(klientId, samochodId, od, od.plusDays(2))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.powody[0]").value("Klient jest zablokowany."));
	}

	@Test
	void samochodWSerwisieNieJestWolnyAniDoRezerwacji() throws Exception {
		mvc.perform(patch("/api/samochody/{id}/status", samochodId)
				.contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"W_SERWISIE\"}"))
				.andExpect(status().isOk());

		czyWolny(od, od.plusDays(2)).andExpect(jsonPath("$[?(@.id == %d)]", samochodId).isEmpty());
		zarezerwuj(klientId, samochodId, od, od.plusDays(2)).andExpect(status().isConflict());
	}

	@Test
	void nieznanyKlientSamochodIWypozyczenieDaja404() throws Exception {
		zarezerwuj(Integer.MAX_VALUE, samochodId, od, od.plusDays(2)).andExpect(status().isNotFound());
		zarezerwuj(klientId, Integer.MAX_VALUE, od, od.plusDays(2)).andExpect(status().isNotFound());
		mvc.perform(get(SCIEZKA + "/{id}", Long.MAX_VALUE)).andExpect(status().isNotFound());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{}",
			"{\"klientId\":0,\"samochodId\":1,\"dataOd\":\"2099-01-01\",\"dataDo\":\"2099-01-02\"}",
			"{\"klientId\":1,\"samochodId\":0,\"dataOd\":\"2099-01-01\",\"dataDo\":\"2099-01-02\"}",
			"{\"klientId\":1,\"samochodId\":1,\"dataOd\":\"2020-01-01\",\"dataDo\":\"2020-01-02\"}",
			"{\"klientId\":1,\"samochodId\":1,\"dataOd\":\"2099-13-01\",\"dataDo\":\"2099-01-02\"}"
	})
	void odrzucaNiepoprawneDaneRezerwacji(String dane) throws Exception {
		mvc.perform(post(SCIEZKA).contentType(MediaType.APPLICATION_JSON).content(dane))
				.andExpect(status().isBadRequest());
	}

	@ParameterizedTest
	@ValueSource(strings = {"?od=2099-01-02&do=2099-01-01", "?od=2099-01-01", "?od=jutro&do=2099-01-02"})
	void odrzucaNiepoprawnyTerminWolnychSamochodow(String parametry) throws Exception {
		mvc.perform(get(SCIEZKA + "/wolne-samochody" + parametry)).andExpect(status().isBadRequest());
	}

	private Integer utworz(String adres, String dane) throws Exception {
		String odpowiedz = mvc.perform(post(adres).contentType(MediaType.APPLICATION_JSON).content(dane))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(odpowiedz, "$.id");
	}

	private ResultActions zarezerwuj(Integer klient, Integer samochod, LocalDate dataOd, LocalDate dataDo)
			throws Exception {
		MockHttpServletRequestBuilder zapytanie = post(SCIEZKA).contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"klientId":%d,"samochodId":%d,"dataOd":"%s","dataDo":"%s"}
						""".formatted(klient, samochod, dataOd, dataDo));
		return mvc.perform(zapytanie);
	}

	private ResultActions czyWolny(LocalDate dataOd, LocalDate dataDo) throws Exception {
		return mvc.perform(get(SCIEZKA + "/wolne-samochody")
				.param("od", dataOd.toString())
				.param("do", dataDo.toString()))
				.andExpect(status().isOk());
	}

}
