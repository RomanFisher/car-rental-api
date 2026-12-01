package pl.wypozyczalnia.wypozyczenia.serwis;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wypozyczalnia.flota.api.DaneSamochodu;
import pl.wypozyczalnia.flota.api.KatalogSamochodow;
import pl.wypozyczalnia.wspolne.blad.BrakZasobuException;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;
import pl.wypozyczalnia.wypozyczenia.model.StatusWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.model.Wypozyczenie;
import pl.wypozyczalnia.wypozyczenia.repozytorium.WypozyczenieRepository;
import pl.wypozyczalnia.wypozyczenia.serwis.cena.KalkulatorKary;

/** Wydanie, zwrot i anulowanie istniejacego wypozyczenia. */
@Service
@Transactional
public class ObslugaWypozyczeniaService {

	private final WypozyczenieRepository repozytorium;
	private final KatalogSamochodow katalog;
	private final KalkulatorKary kalkulatorKary;
	private final Clock zegar;

	public ObslugaWypozyczeniaService(WypozyczenieRepository repozytorium, KatalogSamochodow katalog,
			KalkulatorKary kalkulatorKary, Clock zegar) {
		this.repozytorium = repozytorium;
		this.katalog = katalog;
		this.kalkulatorKary = kalkulatorKary;
		this.zegar = zegar;
	}

	public DaneWypozyczenia wydaj(Long id) {
		Wypozyczenie wypozyczenie = pobierzDoZmiany(id);
		sprawdzSamochodPrzedWydaniem(wypozyczenie);
		wypozyczenie.wydaj(LocalDate.now(zegar));
		return DaneWypozyczenia.odwzoruj(wypozyczenie);
	}

	public DaneWypozyczenia zwroc(Long id) {
		Wypozyczenie wypozyczenie = pobierzDoZmiany(id);
		LocalDate dzisiaj = LocalDate.now(zegar);
		BigDecimal stawkaDobowa = pobierzSamochod(wypozyczenie.getSamochodId()).stawkaDobowa();
		BigDecimal kara = kalkulatorKary.obliczKare(stawkaDobowa, wypozyczenie.getDataDo(), dzisiaj);
		wypozyczenie.zwroc(dzisiaj, kara);
		return DaneWypozyczenia.odwzoruj(wypozyczenie);
	}

	public DaneWypozyczenia anuluj(Long id) {
		Wypozyczenie wypozyczenie = pobierzDoZmiany(id);
		wypozyczenie.anuluj();
		return DaneWypozyczenia.odwzoruj(wypozyczenie);
	}

	private Wypozyczenie pobierzDoZmiany(Long id) {
		return repozytorium.znajdzDoZmiany(id)
				.orElseThrow(() -> new BrakZasobuException(
						"Nie znaleziono wypozyczenia o identyfikatorze " + id + "."));
	}

	private DaneSamochodu pobierzSamochod(Long samochodId) {
		return katalog.znajdz(samochodId)
				.orElseThrow(() -> new BrakZasobuException(
						"Nie znaleziono samochodu o identyfikatorze " + samochodId + "."));
	}

	private void sprawdzSamochodPrzedWydaniem(Wypozyczenie wypozyczenie) {
		if (!pobierzSamochod(wypozyczenie.getSamochodId()).dostepny()) {
			throw new KonfliktException("Samochod nie jest dostepny do wydania.");
		}
		if (repozytorium.existsBySamochodIdAndStatusAndIdNot(
				wypozyczenie.getSamochodId(), StatusWypozyczenia.WYDANE, wypozyczenie.getId())) {
			throw new KonfliktException("Samochod nie zostal jeszcze zwrocony przez poprzedniego klienta.");
		}
	}

}
