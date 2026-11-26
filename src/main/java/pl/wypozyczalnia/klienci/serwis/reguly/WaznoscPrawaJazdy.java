package pl.wypozyczalnia.klienci.serwis.reguly;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Component;
import pl.wypozyczalnia.klienci.model.Klient;

@Component
public class WaznoscPrawaJazdy implements RegulaWynajmu {

	@Override
	public Optional<String> sprawdz(Klient klient, LocalDate dataRozpoczecia, LocalDate dataZwrotu) {
		if (klient.getPrawoJazdyWazneDo().isBefore(dataZwrotu)) {
			return Optional.of("Prawo jazdy musi byc wazne do dnia zwrotu wlacznie.");
		}
		return Optional.empty();
	}

}
