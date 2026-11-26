package pl.wypozyczalnia.wypozyczenia.serwis.cena;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KalkulatorKaryTest {

	private static final LocalDate DATA_DO = LocalDate.of(2027, 5, 10);
	private static final BigDecimal STAWKA = new BigDecimal("100.00");

	private final KalkulatorKary kalkulator = new KalkulatorKary();

	@ParameterizedTest(name = "dni po terminie: {0}, kara: {1}")
	@CsvSource({
			"-2,   0.00",
			"0,    0.00",
			"1,  150.00",
			"5,  750.00"
	})
	void naliczaKareTylkoZaDniPoTerminie(long dniPoTerminie, BigDecimal oczekiwanaKara) {
		BigDecimal kara = kalkulator.obliczKare(STAWKA, DATA_DO, DATA_DO.plusDays(dniPoTerminie));

		assertThat(kara).isEqualTo(oczekiwanaKara);
	}

	@Test
	void zaokraglaKareWGorePrzyPolowieGrosza() {
		BigDecimal kara = kalkulator.obliczKare(new BigDecimal("99.99"), DATA_DO, DATA_DO.plusDays(1));

		assertThat(kara).isEqualTo(new BigDecimal("149.99"));
	}

}
