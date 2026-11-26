package pl.wypozyczalnia.klienci.serwis.reguly;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Component;
import pl.wypozyczalnia.klienci.model.Klient;

@Component
public class MinimalnyWiekKlienta implements RegulaWynajmu {

	private static final int MINIMALNY_WIEK = 21;

	@Override
	public Optional<String> sprawdz(Klient klient, LocalDate dataRozpoczecia, LocalDate dataZwrotu) {
		if (dataRozpoczecia.isBefore(klient.getDataUrodzenia().plusYears(MINIMALNY_WIEK))) {
			return Optional.of("Klient musi miec co najmniej 21 lat w dniu rozpoczecia wynajmu.");
		}
		return Optional.empty();
	}

}
