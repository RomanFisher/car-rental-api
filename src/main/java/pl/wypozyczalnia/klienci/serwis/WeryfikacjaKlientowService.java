package pl.wypozyczalnia.klienci.serwis;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import pl.wypozyczalnia.klienci.api.WeryfikacjaKlientow;
import pl.wypozyczalnia.klienci.api.WynikWeryfikacji;
import pl.wypozyczalnia.klienci.repozytorium.KlientRepository;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;

@Service
public class WeryfikacjaKlientowService implements WeryfikacjaKlientow {

	private final KlientRepository repozytorium;
	private final RegulyWynajmuService reguly;

	public WeryfikacjaKlientowService(KlientRepository repozytorium, RegulyWynajmuService reguly) {
		this.repozytorium = repozytorium;
		this.reguly = reguly;
	}

	@Override
	public WynikWeryfikacji sprawdz(Long klientId, LocalDate dataRozpoczecia, LocalDate dataZwrotu) {
		if (dataRozpoczecia == null || dataZwrotu == null || !dataZwrotu.isAfter(dataRozpoczecia)) {
			throw new NiepoprawneDaneException("Data zwrotu musi byc pozniejsza niz data rozpoczecia.");
		}
		return repozytorium.findById(klientId)
				.map(klient -> new WynikWeryfikacji(true,
						reguly.zbierzPowodyOdmowy(klient, dataRozpoczecia, dataZwrotu)))
				.orElseGet(() -> new WynikWeryfikacji(false, List.of()));
	}

}
