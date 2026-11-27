package pl.wypozyczalnia.flota.serwis;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wypozyczalnia.flota.api.DaneSamochodu;
import pl.wypozyczalnia.flota.api.KatalogSamochodow;
import pl.wypozyczalnia.flota.model.Samochod;
import pl.wypozyczalnia.flota.model.StatusSamochodu;
import pl.wypozyczalnia.flota.repozytorium.SamochodRepository;

@Service
@Transactional(readOnly = true)
public class KatalogSamochodowService implements KatalogSamochodow {

	private final SamochodRepository samochody;

	public KatalogSamochodowService(SamochodRepository samochody) {
		this.samochody = samochody;
	}

	@Override
	public Optional<DaneSamochodu> znajdz(Long samochodId) {
		return samochody.findById(samochodId).map(this::odwzorujDane);
	}

	@Override
	public List<DaneSamochodu> pobierzDostepneDoWynajmu() {
		return samochody.findByStatusOrderById(StatusSamochodu.DOSTEPNY).stream()
				.map(this::odwzorujDane)
				.toList();
	}

	private DaneSamochodu odwzorujDane(Samochod samochod) {
		return new DaneSamochodu(samochod.getId(), samochod.getNumerRejestracyjny(),
				samochod.getMarka(), samochod.getModel(), samochod.getKategoria().getStawkaDobowa(),
				samochod.getStatus() == StatusSamochodu.DOSTEPNY);
	}
}
