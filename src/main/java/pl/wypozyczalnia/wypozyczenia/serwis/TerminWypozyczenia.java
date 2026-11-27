package pl.wypozyczalnia.wypozyczenia.serwis;

import java.time.LocalDate;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;

public record TerminWypozyczenia(LocalDate dataOd, LocalDate dataDo) {

	private static final int MAKSYMALNE_WYPRZEDZENIE_LAT = 5;

	void sprawdz(LocalDate dzisiaj) {
		if (!dataDo.isAfter(dataOd)) {
			throw new NiepoprawneDaneException("Data zwrotu musi byc pozniejsza niz data rozpoczecia.");
		}
		if (dataOd.isBefore(dzisiaj)) {
			throw new NiepoprawneDaneException("Data rozpoczecia nie moze byc z przeszlosci.");
		}
		if (dataDo.isAfter(dzisiaj.plusYears(MAKSYMALNE_WYPRZEDZENIE_LAT))) {
			throw new NiepoprawneDaneException("Data zwrotu moze byc najpozniej za "
					+ MAKSYMALNE_WYPRZEDZENIE_LAT + " lat.");
		}
	}

}
