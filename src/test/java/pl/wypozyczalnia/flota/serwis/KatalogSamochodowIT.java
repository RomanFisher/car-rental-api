package pl.wypozyczalnia.flota.serwis;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;
import pl.wypozyczalnia.flota.api.DaneSamochodu;
import pl.wypozyczalnia.flota.api.KatalogSamochodow;
import pl.wypozyczalnia.flota.model.Kategoria;
import pl.wypozyczalnia.flota.model.Samochod;
import pl.wypozyczalnia.flota.model.StatusSamochodu;
import pl.wypozyczalnia.flota.repozytorium.KategoriaRepository;
import pl.wypozyczalnia.flota.repozytorium.SamochodRepository;

@SpringBootTest
@Import(KonfiguracjaBazyTestowej.class)
class KatalogSamochodowIT {

	private final KatalogSamochodow katalog;
	private final SamochodRepository samochody;
	private final KategoriaRepository kategorie;
	private final List<Long> dodaneSamochody = new ArrayList<>();
	private final List<Long> dodaneKategorie = new ArrayList<>();

	@Autowired
	KatalogSamochodowIT(KatalogSamochodow katalog, SamochodRepository samochody, KategoriaRepository kategorie) {
		this.katalog = katalog;
		this.samochody = samochody;
		this.kategorie = kategorie;
	}

	@AfterEach
	void usunDaneTestowe() {
		samochody.deleteAllById(dodaneSamochody);
		kategorie.deleteAllById(dodaneKategorie);
	}

	@Test
	void zwracaDaneSamochoduZeStawkaKategoriiIKontrolujeDostepnosc() {
		Kategoria ekonomiczna = dodajKategorie("Ekonomiczna F4", "92.50");
		Kategoria premium = dodajKategorie("Premium F4", "175.25");
		Long dostepny = dodajSamochod("F4-01", ekonomiczna, StatusSamochodu.DOSTEPNY);
		Long wSerwisie = dodajSamochod("F4-02", premium, StatusSamochodu.W_SERWISIE);
		Long wycofany = dodajSamochod("F4-03", premium, StatusSamochodu.WYCOFANY);

		DaneSamochodu dane = katalog.znajdz(dostepny).orElseThrow();
		assertThat(dane).isEqualTo(new DaneSamochodu(
				dostepny, "F4-01", "Toyota", "Yaris", new BigDecimal("92.50"), true));

		DaneSamochodu daneSerwisowanego = katalog.znajdz(wSerwisie).orElseThrow();
		assertThat(daneSerwisowanego.stawkaDobowa()).isEqualByComparingTo("175.25");
		assertThat(daneSerwisowanego.dostepny()).isFalse();
		assertThat(katalog.znajdz(wycofany).orElseThrow().dostepny()).isFalse();
		assertThat(katalog.znajdz(Long.MAX_VALUE)).isEmpty();

		List<DaneSamochodu> dostepne = katalog.pobierzDostepneDoWynajmu();
		assertThat(dostepne).contains(dane);
		assertThat(dostepne).extracting(DaneSamochodu::id).doesNotContain(wSerwisie, wycofany);
	}

	private Kategoria dodajKategorie(String nazwa, String stawka) {
		Kategoria kategoria = kategorie.saveAndFlush(new Kategoria(nazwa, new BigDecimal(stawka)));
		dodaneKategorie.add(kategoria.getId());
		return kategoria;
	}

	private Long dodajSamochod(String numer, Kategoria kategoria, StatusSamochodu status) {
		Samochod samochod = new Samochod(numer, "Toyota", "Yaris", 2024, kategoria);
		samochod.zmienStatus(status);
		Long id = samochody.saveAndFlush(samochod).getId();
		dodaneSamochody.add(id);
		return id;
	}
}
