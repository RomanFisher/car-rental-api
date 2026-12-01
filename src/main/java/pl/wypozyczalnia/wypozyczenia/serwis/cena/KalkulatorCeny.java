package pl.wypozyczalnia.wypozyczenia.serwis.cena;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;

@Component
public class KalkulatorCeny {

	private static final String ZA_KROTKI_TERMIN = "Wypozyczenie musi trwac co najmniej jedna dobe.";

	private final List<StrategiaCeny> strategie;

	public KalkulatorCeny(List<StrategiaCeny> strategie) {
		this.strategie = List.copyOf(strategie);
	}

	public BigDecimal obliczCene(BigDecimal stawkaDobowa, LocalDate dataOd, LocalDate dataDo) {
		long liczbaDob = ChronoUnit.DAYS.between(dataOd, dataDo);
		return strategie.stream()
				.filter(strategia -> strategia.podajMinimalnaLiczbeDob() <= liczbaDob)
				.max(Comparator.comparingLong(StrategiaCeny::podajMinimalnaLiczbeDob))
				.orElseThrow(() -> new NiepoprawneDaneException(ZA_KROTKI_TERMIN))
				.obliczCene(stawkaDobowa, liczbaDob);
	}

}
