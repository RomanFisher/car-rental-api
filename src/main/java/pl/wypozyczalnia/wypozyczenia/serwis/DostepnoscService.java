package pl.wypozyczalnia.wypozyczenia.serwis;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import pl.wypozyczalnia.flota.api.DaneSamochodu;
import pl.wypozyczalnia.flota.api.KatalogSamochodow;
import pl.wypozyczalnia.wypozyczenia.repozytorium.WypozyczenieRepository;

@Service
public class DostepnoscService {

	private final KatalogSamochodow katalog;
	private final WypozyczenieRepository repozytorium;
	private final Clock zegar;

	public DostepnoscService(KatalogSamochodow katalog, WypozyczenieRepository repozytorium, Clock zegar) {
		this.katalog = katalog;
		this.repozytorium = repozytorium;
		this.zegar = zegar;
	}

	public List<DaneSamochodu> pobierzWolneSamochody(TerminWypozyczenia termin) {
		Set<Long> zajete = znajdzZajete(termin);
		return katalog.pobierzDostepneDoWynajmu().stream()
				.filter(samochod -> !zajete.contains(samochod.id()))
				.toList();
	}

	boolean czyZajety(Long samochodId, TerminWypozyczenia termin) {
		return znajdzZajete(termin).contains(samochodId);
	}

	private Set<Long> znajdzZajete(TerminWypozyczenia termin) {
		LocalDate dzisiaj = LocalDate.now(zegar);
		termin.sprawdz(dzisiaj);
		return repozytorium.znajdzZajeteSamochody(termin.dataOd(), termin.dataDo(), dzisiaj);
	}

}
