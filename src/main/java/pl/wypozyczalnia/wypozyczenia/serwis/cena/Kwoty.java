package pl.wypozyczalnia.wypozyczenia.serwis.cena;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class Kwoty {

	private static final int MIEJSCA_PO_PRZECINKU = 2;

	private Kwoty() {
	}

	static BigDecimal zaokraglij(BigDecimal kwota) {
		return kwota.setScale(MIEJSCA_PO_PRZECINKU, RoundingMode.HALF_UP);
	}

}
