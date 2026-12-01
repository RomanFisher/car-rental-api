package pl.wypozyczalnia.flota.serwis;

import java.time.Clock;
import java.time.Year;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wypozyczalnia.flota.model.Kategoria;
import pl.wypozyczalnia.flota.model.Samochod;
import pl.wypozyczalnia.flota.model.StatusSamochodu;
import pl.wypozyczalnia.flota.repozytorium.KategoriaRepository;
import pl.wypozyczalnia.flota.repozytorium.SamochodRepository;
import pl.wypozyczalnia.wspolne.blad.BrakZasobuException;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;

@Service
public class SamochodService {

	private static final int MINIMALNY_ROK_PRODUKCJI = 1990;
	private static final String UNIKALNY_NUMER = "uq_samochod_numer_rejestracyjny";

	private final SamochodRepository samochody;
	private final KategoriaRepository kategorie;
	private final Clock zegar;

	public SamochodService(SamochodRepository samochody, KategoriaRepository kategorie, Clock zegar) {
		this.samochody = samochody;
		this.kategorie = kategorie;
		this.zegar = zegar;
	}

	public DaneSamochoduFloty dodaj(DaneNowegoSamochodu dane) {
		sprawdzRokProdukcji(dane.rokProdukcji());
		Kategoria kategoria = kategorie.findById(dane.kategoriaId())
				.orElseThrow(() -> new BrakZasobuException(
						"Nie znaleziono kategorii o ID " + dane.kategoriaId() + "."));
		Samochod samochod = new Samochod(dane.numerRejestracyjny(), dane.marka(), dane.model(),
				dane.rokProdukcji(), kategoria);
		try {
			return odwzorujDane(samochody.saveAndFlush(samochod));
		} catch (DataIntegrityViolationException wyjatek) {
			if (wyjatek.getCause() instanceof ConstraintViolationException naruszenie
					&& UNIKALNY_NUMER.equals(naruszenie.getConstraintName())) {
				throw new KonfliktException("Samochod o tym numerze rejestracyjnym juz istnieje.");
			}
			throw wyjatek;
		}
	}

	@Transactional(readOnly = true)
	public DaneSamochoduFloty pobierz(Long id) {
		return samochody.findById(id)
				.map(this::odwzorujDane)
				.orElseThrow(() -> utworzBrakSamochodu(id));
	}

	@Transactional
	public DaneSamochoduFloty zmienStatus(Long id, StatusSamochodu status) {
		Samochod samochod = samochody.znajdzDoZmiany(id)
				.orElseThrow(() -> utworzBrakSamochodu(id));
		samochod.zmienStatus(status);
		return odwzorujDane(samochod);
	}

	private BrakZasobuException utworzBrakSamochodu(Long id) {
		return new BrakZasobuException("Nie znaleziono samochodu o identyfikatorze " + id + ".");
	}

	@Transactional(readOnly = true)
	public List<DaneSamochoduFloty> wyszukaj(Long kategoriaId, StatusSamochodu status) {
		return wybierzSamochody(kategoriaId, status).stream()
				.map(this::odwzorujDane)
				.toList();
	}

	private List<Samochod> wybierzSamochody(Long kategoriaId, StatusSamochodu status) {
		if (kategoriaId != null && status != null) {
			return samochody.findByKategoriaIdAndStatusOrderById(kategoriaId, status);
		}
		if (kategoriaId != null) {
			return samochody.findByKategoriaIdOrderById(kategoriaId);
		}
		if (status != null) {
			return samochody.findByStatusOrderById(status);
		}
		return samochody.findAll(Sort.by("id"));
	}

	private void sprawdzRokProdukcji(int rokProdukcji) {
		int maksymalnyRokProdukcji = Year.now(zegar).getValue() + 1;
		if (rokProdukcji < MINIMALNY_ROK_PRODUKCJI || rokProdukcji > maksymalnyRokProdukcji) {
			throw new NiepoprawneDaneException("Rok produkcji musi byc od "
					+ MINIMALNY_ROK_PRODUKCJI + " do " + maksymalnyRokProdukcji + ".");
		}
	}

	private DaneSamochoduFloty odwzorujDane(Samochod samochod) {
		return new DaneSamochoduFloty(samochod.getId(), samochod.getNumerRejestracyjny(),
				samochod.getMarka(), samochod.getModel(), samochod.getRokProdukcji(),
				samochod.getKategoria().getId(), samochod.getStatus());
	}
}
