package pl.wypozyczalnia.wypozyczenia.serwis.cena;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
class CenaStandardowa extends CenaProgowa {

	private static final long MINIMALNA_LICZBA_DOB = 1;

	CenaStandardowa() {
		super(MINIMALNA_LICZBA_DOB, BigDecimal.ONE);
	}

}
