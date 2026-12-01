package pl.wypozyczalnia.wypozyczenia.serwis.cena;

import java.math.BigDecimal;

/** Wspolne liczenie dla progow, ktore roznia sie tylko dlugoscia i rabatem. */
abstract class CenaProgowa implements StrategiaCeny {

	private final long minimalnaLiczbaDob;
	private final BigDecimal czescCenyPoRabacie;

	protected CenaProgowa(long minimalnaLiczbaDob, BigDecimal czescCenyPoRabacie) {
		this.minimalnaLiczbaDob = minimalnaLiczbaDob;
		this.czescCenyPoRabacie = czescCenyPoRabacie;
	}

	@Override
	public long podajMinimalnaLiczbeDob() {
		return minimalnaLiczbaDob;
	}

	@Override
	public BigDecimal obliczCene(BigDecimal stawkaDobowa, long liczbaDob) {
		BigDecimal cenaBezRabatu = stawkaDobowa.multiply(BigDecimal.valueOf(liczbaDob));
		return Kwoty.zaokraglij(cenaBezRabatu.multiply(czescCenyPoRabacie));
	}

}
