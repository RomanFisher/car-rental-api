package pl.wypozyczalnia.wypozyczenia.serwis;

import java.util.List;
import org.springframework.stereotype.Service;
import pl.wypozyczalnia.wspolne.blad.BrakZasobuException;
import pl.wypozyczalnia.wypozyczenia.repozytorium.WypozyczenieRepository;

@Service
public class WypozyczenieService {

	private final WypozyczenieRepository repozytorium;

	public WypozyczenieService(WypozyczenieRepository repozytorium) {
		this.repozytorium = repozytorium;
	}

	public List<DaneWypozyczenia> pobierzDlaKlienta(Long klientId) {
		return repozytorium.findByKlientIdOrderById(klientId).stream()
				.map(DaneWypozyczenia::odwzoruj)
				.toList();
	}

	public DaneWypozyczenia pobierz(Long id) {
		return repozytorium.findById(id)
				.map(DaneWypozyczenia::odwzoruj)
				.orElseThrow(() -> new BrakZasobuException(
						"Nie znaleziono wypozyczenia o identyfikatorze " + id + "."));
	}

}
