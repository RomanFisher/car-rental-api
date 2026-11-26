package pl.wypozyczalnia.klienci.serwis;

import java.time.Clock;
import java.time.LocalDate;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import pl.wypozyczalnia.klienci.model.Klient;
import pl.wypozyczalnia.klienci.repozytorium.KlientRepository;
import pl.wypozyczalnia.wspolne.blad.BrakZasobuException;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;

@Service
public class KlientService {

	private static final String UNIKALNY_EMAIL = "uq_klient_email";
	private static final String UNIKALNY_NUMER_PRAWA_JAZDY = "uq_klient_numer_prawa_jazdy";

	private final KlientRepository repozytorium;
	private final Clock zegar;

	public KlientService(KlientRepository repozytorium, Clock zegar) {
		this.repozytorium = repozytorium;
		this.zegar = zegar;
	}

	public DaneKlienta zarejestruj(DaneRejestracjiKlienta dane) {
		sprawdzDaty(dane);
		Klient klient = new Klient(dane.imie(), dane.nazwisko(), dane.email(), dane.dataUrodzenia(),
				dane.numerPrawaJazdy(), dane.prawoJazdyOd(), dane.prawoJazdyWazneDo());
		try {
			return odwzorujDane(repozytorium.saveAndFlush(klient));
		} catch (DataIntegrityViolationException wyjatek) {
			if (wyjatek.getCause() instanceof ConstraintViolationException naruszenie) {
				String ograniczenie = naruszenie.getConstraintName();
				if (UNIKALNY_EMAIL.equals(ograniczenie)) {
					throw new KonfliktException("Klient z tym adresem email juz istnieje.");
				}
				if (UNIKALNY_NUMER_PRAWA_JAZDY.equals(ograniczenie)) {
					throw new KonfliktException("Klient z tym numerem prawa jazdy juz istnieje.");
				}
			}
			throw wyjatek;
		}
	}

	public DaneKlienta pobierz(Long id) {
		return repozytorium.findById(id)
				.map(this::odwzorujDane)
				.orElseThrow(() -> new BrakZasobuException(
						"Nie znaleziono klienta o identyfikatorze " + id + "."));
	}

	private void sprawdzDaty(DaneRejestracjiKlienta dane) {
		LocalDate dzisiaj = LocalDate.now(zegar);
		if (!dane.dataUrodzenia().isBefore(dzisiaj)) {
			throw new NiepoprawneDaneException("Data urodzenia musi byc w przeszlosci.");
		}
		if (!dane.prawoJazdyOd().isAfter(dane.dataUrodzenia()) || dane.prawoJazdyOd().isAfter(dzisiaj)) {
			throw new NiepoprawneDaneException(
					"Data wydania prawa jazdy musi byc po urodzeniu i nie moze byc przyszla.");
		}
		if (dane.prawoJazdyWazneDo().isBefore(dane.prawoJazdyOd())) {
			throw new NiepoprawneDaneException(
					"Data waznosci prawa jazdy nie moze poprzedzac daty wydania.");
		}
	}

	private DaneKlienta odwzorujDane(Klient klient) {
		return new DaneKlienta(klient.getId(), klient.getImie(), klient.getNazwisko(), klient.getEmail(),
				klient.getDataUrodzenia(), klient.getNumerPrawaJazdy(), klient.getPrawoJazdyOd(),
				klient.getPrawoJazdyWazneDo(), klient.isZablokowany());
	}

}
