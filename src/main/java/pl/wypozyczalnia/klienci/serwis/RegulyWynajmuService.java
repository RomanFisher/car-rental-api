package pl.wypozyczalnia.klienci.serwis;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import pl.wypozyczalnia.klienci.model.Klient;
import pl.wypozyczalnia.klienci.serwis.reguly.RegulaWynajmu;

@Service
public class RegulyWynajmuService {

	private final List<RegulaWynajmu> reguly;

	public RegulyWynajmuService(List<RegulaWynajmu> reguly) {
		this.reguly = List.copyOf(reguly);
	}

	public List<String> zbierzPowodyOdmowy(Klient klient, LocalDate dataRozpoczecia, LocalDate dataZwrotu) {
		return reguly.stream()
				.map(regula -> regula.sprawdz(klient, dataRozpoczecia, dataZwrotu))
				.flatMap(Optional::stream)
				.toList();
	}

}
