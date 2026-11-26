package pl.wypozyczalnia.klienci.serwis.reguly;

import java.time.LocalDate;
import java.util.Optional;
import pl.wypozyczalnia.klienci.model.Klient;

public interface RegulaWynajmu {

	Optional<String> sprawdz(Klient klient, LocalDate dataRozpoczecia, LocalDate dataZwrotu);

}
