package pl.wypozyczalnia.flota.serwis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.support.TransactionTemplate;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;
import pl.wypozyczalnia.flota.model.Kategoria;
import pl.wypozyczalnia.flota.model.Samochod;
import pl.wypozyczalnia.flota.model.StatusSamochodu;
import pl.wypozyczalnia.flota.repozytorium.KategoriaRepository;
import pl.wypozyczalnia.flota.repozytorium.SamochodRepository;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;

// Serwis musi otworzyc transakcje bez pomocy transakcji testowej.
@SpringBootTest
@Import(KonfiguracjaBazyTestowej.class)
class ZmianaStatusuIT {

	private final SamochodService serwis;
	private final SamochodRepository samochody;
	private final KategoriaRepository kategorie;
	private final TransactionTemplate transakcja;

	private Long kategoriaId;
	private Long samochodId;

	@Autowired
	ZmianaStatusuIT(SamochodService serwis, SamochodRepository samochody, KategoriaRepository kategorie,
			TransactionTemplate transakcja) {
		this.serwis = serwis;
		this.samochody = samochody;
		this.kategorie = kategorie;
		this.transakcja = transakcja;
	}

	@BeforeEach
	void dodajSamochod() {
		Kategoria kategoria = kategorie.saveAndFlush(new Kategoria("Transakcje F4", BigDecimal.TEN));
		kategoriaId = kategoria.getId();
		samochodId = samochody.saveAndFlush(new Samochod("F4TX", "Toyota", "Yaris", 2024, kategoria)).getId();
	}

	@AfterEach
	void usunDaneTestowe() {
		if (samochodId != null) {
			samochody.deleteById(samochodId);
		}
		if (kategoriaId != null) {
			kategorie.deleteById(kategoriaId);
		}
	}

	@Test
	void zapisujeNowyStatusWBazie() {
		serwis.zmienStatus(samochodId, StatusSamochodu.W_SERWISIE);

		assertThat(samochody.findById(samochodId).orElseThrow().getStatus())
				.isEqualTo(StatusSamochodu.W_SERWISIE);
	}

	@Test
	void rownoleglaZmianaCzekaNaWycofanieIJestOdrzucana() {
		CompletableFuture<Void> przywrocenie = transakcja.execute(stan -> {
			serwis.zmienStatus(samochodId, StatusSamochodu.WYCOFANY);
			CompletableFuture<Void> rozpoczecie = new CompletableFuture<>();
			CompletableFuture<Void> drugaZmiana = CompletableFuture.runAsync(() -> {
				rozpoczecie.complete(null);
				serwis.zmienStatus(samochodId, StatusSamochodu.DOSTEPNY);
			});
			assertThatCode(() -> rozpoczecie.get(5, TimeUnit.SECONDS)).doesNotThrowAnyException();
			assertThatThrownBy(() -> drugaZmiana.get(1, TimeUnit.SECONDS))
					.isInstanceOf(TimeoutException.class);
			return drugaZmiana;
		});

		assertThatThrownBy(() -> przywrocenie.get(5, TimeUnit.SECONDS))
				.isInstanceOf(ExecutionException.class)
				.hasCauseInstanceOf(KonfliktException.class);
		assertThat(samochody.findById(samochodId).orElseThrow().getStatus())
				.isEqualTo(StatusSamochodu.WYCOFANY);
	}
}
