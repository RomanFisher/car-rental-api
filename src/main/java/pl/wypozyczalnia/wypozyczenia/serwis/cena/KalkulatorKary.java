package pl.wypozyczalnia.wypozyczenia.serwis.cena;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

@Component
public class KalkulatorKary {

	private static final BigDecimal MNOZNIK_STAWKI = new BigDecimal("1.50");

	/** Zwrot w terminie lub przed terminem daje kare 0.00. */
	public BigDecimal obliczKare(BigDecimal stawkaDobowa, LocalDate dataDo, LocalDate dataZwrotu) {
		long dniSpoznienia = Math.max(0, ChronoUnit.DAYS.between(dataDo, dataZwrotu));
		BigDecimal karaZaDzien = stawkaDobowa.multiply(MNOZNIK_STAWKI);
		return Kwoty.zaokraglij(karaZaDzien.multiply(BigDecimal.valueOf(dniSpoznienia)));
	}

}
