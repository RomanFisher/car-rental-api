package pl.wypozyczalnia.flota.serwis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import pl.wypozyczalnia.flota.model.Kategoria;
import pl.wypozyczalnia.flota.model.Samochod;
import pl.wypozyczalnia.flota.model.StatusSamochodu;
import pl.wypozyczalnia.flota.repozytorium.KategoriaRepository;
import pl.wypozyczalnia.flota.repozytorium.SamochodRepository;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;

class SamochodServiceTest {

	private final SamochodRepository samochody = mock(SamochodRepository.class);
	private final KategoriaRepository kategorie = mock(KategoriaRepository.class);
	private final Clock zegar = Clock.fixed(Instant.parse("2030-06-01T12:00:00Z"), ZoneOffset.UTC);
	private final SamochodService serwis = new SamochodService(samochody, kategorie, zegar);

	@ParameterizedTest
	@ValueSource(ints = {1990, 2030, 2031})
	void akceptujeLataWZakresie(int rok) {
		when(kategorie.findById(1L)).thenReturn(Optional.of(new Kategoria("Ekonomiczna", BigDecimal.TEN)));
		when(samochody.saveAndFlush(any(Samochod.class))).thenAnswer(wywolanie -> wywolanie.getArgument(0));

		DaneNowegoSamochodu dane = new DaneNowegoSamochodu(" lu  12345\t", "Toyota", "Yaris", rok, 1L);
		DaneSamochoduFloty samochod = serwis.dodaj(dane);

		assertThat(samochod.rokProdukcji()).isEqualTo(rok);
		assertThat(samochod.numerRejestracyjny()).isEqualTo("LU12345");
		assertThat(samochod.status()).isEqualTo(StatusSamochodu.DOSTEPNY);
	}

	@Test
	void innychNaruszenBazyNieZamieniaNaKonflikt() {
		ConstraintViolationException naruszenie = new ConstraintViolationException(
				"Inny blad", new SQLException(), "ck_samochod_status");
		DataIntegrityViolationException blad = new DataIntegrityViolationException("Inny blad", naruszenie);
		when(kategorie.findById(1L)).thenReturn(Optional.of(new Kategoria("Ekonomiczna", BigDecimal.TEN)));
		when(samochody.saveAndFlush(any(Samochod.class))).thenThrow(blad);

		DaneNowegoSamochodu dane = new DaneNowegoSamochodu("LU12345", "Toyota", "Yaris", 2030, 1L);

		assertThatThrownBy(() -> serwis.dodaj(dane)).isSameAs(blad);
	}

	@ParameterizedTest
	@ValueSource(ints = {1989, 2032})
	void odrzucaLataPozaZakresem(int rok) {
		DaneNowegoSamochodu dane = new DaneNowegoSamochodu("LU12345", "Toyota", "Yaris", rok, 1L);

		assertThatThrownBy(() -> serwis.dodaj(dane))
				.isInstanceOf(NiepoprawneDaneException.class)
				.hasMessage("Rok produkcji musi byc od 1990 do 2031.");
		verifyNoInteractions(kategorie, samochody);
	}
}
