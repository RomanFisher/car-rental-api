package pl.wypozyczalnia.wypozyczenia.serwis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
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
import pl.wypozyczalnia.wspolne.blad.KonfliktException;
import pl.wypozyczalnia.wypozyczenia.model.StatusWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.model.Wypozyczenie;
import pl.wypozyczalnia.wypozyczenia.repozytorium.WypozyczenieRepository;

// Bez transakcji testowej: serwis sam musi otworzyc transakcje i zablokowac wiersz.
@SpringBootTest
@Import(KonfiguracjaBazyTestowej.class)
class ObslugaTransakcjeIT {

	@Autowired
	private ObslugaWypozyczeniaService serwis;

	@Autowired
	private WypozyczenieRepository repozytorium;

	@Autowired
	private TransactionTemplate transakcja;

	private Long id;

	@BeforeEach
	void dodajRezerwacje() {
		LocalDate od = LocalDate.of(2029, 5, 10);
		Instant utworzono = Instant.parse("2029-05-01T10:00:00Z");
		Wypozyczenie rezerwacja = new Wypozyczenie(1L, 902L, od, od.plusDays(2), BigDecimal.TEN, utworzono);
		id = repozytorium.saveAndFlush(rezerwacja).getId();
	}

	@AfterEach
	void usunRezerwacje() {
		repozytorium.deleteById(id);
	}

	@Test
	void zapisujeNowyStatusWBazie() {
		serwis.anuluj(id);

		assertThat(pobierzStatus()).isEqualTo(StatusWypozyczenia.ANULOWANE);
	}

	@Test
	void rownoleglaOperacjaCzekaIWidziNowyStatus() {
		CompletableFuture<Void> druga = transakcja.execute(stan -> {
			serwis.anuluj(id);
			CompletableFuture<Void> rozpoczecie = new CompletableFuture<>();
			CompletableFuture<Void> rownolegla = CompletableFuture.runAsync(() -> {
				rozpoczecie.complete(null);
				serwis.anuluj(id);
			});
			assertThatCode(() -> rozpoczecie.get(5, TimeUnit.SECONDS)).doesNotThrowAnyException();
			assertThatThrownBy(() -> rownolegla.get(1, TimeUnit.SECONDS))
					.isInstanceOf(TimeoutException.class);
			return rownolegla;
		});

		assertThatThrownBy(() -> druga.get(5, TimeUnit.SECONDS))
				.isInstanceOf(ExecutionException.class)
				.hasCauseInstanceOf(KonfliktException.class);
	}

	private StatusWypozyczenia pobierzStatus() {
		return repozytorium.findById(id).orElseThrow().getStatus();
	}

}
