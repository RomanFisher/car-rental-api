package pl.wypozyczalnia.flota.serwis;

import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import pl.wypozyczalnia.flota.model.Kategoria;
import pl.wypozyczalnia.flota.repozytorium.KategoriaRepository;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;

@Service
public class KategoriaService {

	private static final String UNIKALNA_NAZWA = "uq_kategoria_nazwa";

	private final KategoriaRepository repozytorium;

	public KategoriaService(KategoriaRepository repozytorium) {
		this.repozytorium = repozytorium;
	}

	public DaneKategorii dodaj(DaneNowejKategorii dane) {
		Kategoria kategoria = new Kategoria(dane.nazwa(), dane.stawkaDobowa());
		try {
			return odwzorujDane(repozytorium.saveAndFlush(kategoria));
		} catch (DataIntegrityViolationException wyjatek) {
			if (wyjatek.getCause() instanceof ConstraintViolationException naruszenie
					&& UNIKALNA_NAZWA.equals(naruszenie.getConstraintName())) {
				throw new KonfliktException("Kategoria o tej nazwie juz istnieje.");
			}
			throw wyjatek;
		}
	}

	public List<DaneKategorii> pobierzWszystkie() {
		return repozytorium.findAll(Sort.by("id")).stream()
				.map(this::odwzorujDane)
				.toList();
	}

	private DaneKategorii odwzorujDane(Kategoria kategoria) {
		return new DaneKategorii(kategoria.getId(), kategoria.getNazwa(), kategoria.getStawkaDobowa());
	}
}
