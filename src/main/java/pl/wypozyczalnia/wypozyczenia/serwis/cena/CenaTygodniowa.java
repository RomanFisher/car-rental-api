package pl.wypozyczalnia.wypozyczenia.serwis.cena;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/** Od 7 dob rabat 10%. */
@Component
class CenaTygodniowa extends CenaProgowa {

	private static final long MINIMALNA_LICZBA_DOB = 7;
	private static final BigDecimal CZESC_CENY_PO_RABACIE = new BigDecimal("0.90");

	CenaTygodniowa() {
		super(MINIMALNA_LICZBA_DOB, CZESC_CENY_PO_RABACIE);
	}

}
