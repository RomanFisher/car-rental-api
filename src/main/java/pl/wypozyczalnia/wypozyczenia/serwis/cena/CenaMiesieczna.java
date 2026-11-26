package pl.wypozyczalnia.wypozyczenia.serwis.cena;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/** Od 30 dob rabat 20%. */
@Component
class CenaMiesieczna extends CenaProgowa {

	private static final long MINIMALNA_LICZBA_DOB = 30;
	private static final BigDecimal CZESC_CENY_PO_RABACIE = new BigDecimal("0.80");

	CenaMiesieczna() {
		super(MINIMALNA_LICZBA_DOB, CZESC_CENY_PO_RABACIE);
	}

}
