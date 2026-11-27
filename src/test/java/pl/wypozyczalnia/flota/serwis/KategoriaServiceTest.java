package pl.wypozyczalnia.flota.serwis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import pl.wypozyczalnia.flota.model.Kategoria;
import pl.wypozyczalnia.flota.repozytorium.KategoriaRepository;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;

class KategoriaServiceTest {

	private final KategoriaRepository repozytorium = mock(KategoriaRepository.class);
	private final KategoriaService serwis = new KategoriaService(repozytorium);

	@Test
	void usuwaBialeZnakiZBrzegowNazwyIZwracaDaneKategorii() {
		when(repozytorium.saveAndFlush(any(Kategoria.class))).thenAnswer(wywolanie -> wywolanie.getArgument(0));

		DaneKategorii dane = serwis.dodaj(new DaneNowejKategorii(" Ekonomiczna ", BigDecimal.TEN));

		assertThat(dane.nazwa()).isEqualTo("Ekonomiczna");
		assertThat(dane.stawkaDobowa()).isEqualByComparingTo(BigDecimal.TEN);
	}

	@Test
	void zamieniaNaruszenieUnikalnosciNazwyNaKonflikt() {
		ConstraintViolationException naruszenie =
				new ConstraintViolationException("Duplikat", new SQLException(), "uq_kategoria_nazwa");
		when(repozytorium.saveAndFlush(any(Kategoria.class)))
				.thenThrow(new DataIntegrityViolationException("Duplikat", naruszenie));

		assertThatThrownBy(() -> serwis.dodaj(new DaneNowejKategorii("Ekonomiczna", BigDecimal.TEN)))
				.isInstanceOf(KonfliktException.class)
				.hasMessage("Kategoria o tej nazwie juz istnieje.");
	}

	@Test
	void innychNaruszenBazyNieZamieniaNaKonflikt() {
		ConstraintViolationException naruszenie =
				new ConstraintViolationException(
						"Inny blad", new SQLException(), "ck_kategoria_stawka");
		DataIntegrityViolationException blad =
				new DataIntegrityViolationException("Inny blad", naruszenie);
		when(repozytorium.saveAndFlush(any(Kategoria.class))).thenThrow(blad);

		assertThatThrownBy(() -> serwis.dodaj(new DaneNowejKategorii("Ekonomiczna", BigDecimal.TEN)))
				.isSameAs(blad);
	}

	@Test
	void odwzorowujeListeKategoriiNaDto() {
		when(repozytorium.findAll(Sort.by("id")))
				.thenReturn(List.of(new Kategoria("Ekonomiczna", BigDecimal.TEN)));

		assertThat(serwis.pobierzWszystkie())
				.containsExactly(new DaneKategorii(null, "Ekonomiczna", BigDecimal.TEN));
	}
}
