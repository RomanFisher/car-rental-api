package pl.wypozyczalnia.wypozyczenia.serwis;

import org.springframework.stereotype.Service;
import pl.wypozyczalnia.wspolne.blad.BrakZasobuException;
import pl.wypozyczalnia.wypozyczenia.repozytorium.WypozyczenieRepository;

@Service
public class WypozyczenieService {

	private final WypozyczenieRepository repozytorium;

	public WypozyczenieService(WypozyczenieRepository repozytorium) {
		this.repozytorium = repozytorium;
	}

	public DaneWypozyczenia pobierz(Long id) {
		return repozytorium.findById(id)
				.map(DaneWypozyczenia::z)
				.orElseThrow(() -> new BrakZasobuException(
						"Nie znaleziono wypozyczenia o identyfikatorze " + id + "."));
	}

}
