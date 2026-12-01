package pl.wypozyczalnia.wypozyczenia.serwis.cena;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;

class KalkulatorCenyTest {

	private static final LocalDate DATA_OD = LocalDate.of(2027, 5, 1);
	private static final BigDecimal STAWKA = new BigDecimal("100.00");

	// kolejnosc strategii jest celowo pomieszana, bo nie moze wplywac na wynik
	private final KalkulatorCeny kalkulator = new KalkulatorCeny(
			List.of(new CenaTygodniowa(), new CenaMiesieczna(), new CenaStandardowa()));

	@ParameterizedTest(name = "liczba dob: {0}, cena: {1}")
	@CsvSource({
			"1,   100.00",
			"6,   600.00",
			"7,   630.00",
			"29, 2610.00",
			"30, 2400.00",
			"45, 3600.00"
	})
	void stosujeRabatZaleznyOdLiczbyDob(long liczbaDob, BigDecimal oczekiwanaCena) {
		BigDecimal cena = kalkulator.obliczCene(STAWKA, DATA_OD, DATA_OD.plusDays(liczbaDob));

		assertThat(cena).isEqualTo(oczekiwanaCena);
	}

	@Test
	void zaokraglaDoDwochMiejscPoPrzecinku() {
		BigDecimal cena = kalkulator.obliczCene(new BigDecimal("99.99"), DATA_OD, DATA_OD.plusDays(7));

		assertThat(cena).isEqualTo(new BigDecimal("629.94"));
	}

	@ParameterizedTest
	@ValueSource(longs = {0, -3})
	void odrzucaTerminKrotszyNizJednaDoba(long liczbaDob) {
		assertThatThrownBy(() -> kalkulator.obliczCene(STAWKA, DATA_OD, DATA_OD.plusDays(liczbaDob)))
				.isInstanceOf(NiepoprawneDaneException.class);
	}

	@Test
	void nowaStrategiaDzialaBezZmianWKalkulatorze() {
		StrategiaCeny ryczaltOdDwochDob = new CenaProgowa(2, new BigDecimal("0.50")) {
		};
		KalkulatorCeny zNowaStrategia = new KalkulatorCeny(List.of(new CenaStandardowa(), ryczaltOdDwochDob));

		BigDecimal cena = zNowaStrategia.obliczCene(STAWKA, DATA_OD, DATA_OD.plusDays(4));

		assertThat(cena).isEqualTo(new BigDecimal("200.00"));
	}

	@Test
	void springZnajdujeWszystkieStrategie() {
		String pakiet = KalkulatorCeny.class.getPackageName();

		try (var kontekst = new AnnotationConfigApplicationContext(pakiet)) {
			assertThat(kontekst.getBeansOfType(StrategiaCeny.class).values())
					.extracting(StrategiaCeny::podajMinimalnaLiczbeDob)
					.containsExactlyInAnyOrder(1L, 7L, 30L);
		}
	}

}
