package pl.wypozyczalnia.klienci.serwis.reguly;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Component;
import pl.wypozyczalnia.klienci.model.Klient;

@Component
public class MinimalnyStazPrawaJazdy implements RegulaWynajmu {

	private static final int MINIMALNY_STAZ_W_LATACH = 1;

	@Override
	public Optional<String> sprawdz(Klient klient, LocalDate dataRozpoczecia, LocalDate dataZwrotu) {
		LocalDate rocznicaWydania = klient.getPrawoJazdyOd().plusYears(MINIMALNY_STAZ_W_LATACH);
		if (dataRozpoczecia.isBefore(rocznicaWydania)) {
			return Optional.of("Prawo jazdy musi byc wydane co najmniej rok przed wynajmem.");
		}
		return Optional.empty();
	}

}
