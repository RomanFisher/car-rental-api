package pl.wypozyczalnia.klienci.serwis.reguly;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Component;
import pl.wypozyczalnia.klienci.model.Klient;

@Component
public class BrakBlokadyKlienta implements RegulaWynajmu {

	@Override
	public Optional<String> sprawdz(Klient klient, LocalDate dataRozpoczecia, LocalDate dataZwrotu) {
		if (klient.isZablokowany()) {
			return Optional.of("Klient jest zablokowany.");
		}
		return Optional.empty();
	}

}
