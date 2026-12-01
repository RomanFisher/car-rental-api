package pl.wypozyczalnia.klienci.serwis;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wypozyczalnia.klienci.model.Klient;
import pl.wypozyczalnia.klienci.repozytorium.KlientRepository;
import pl.wypozyczalnia.wspolne.blad.BrakZasobuException;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;

@Service
public class KlientService {

	// daty spoza tego zakresu baza odrzuca bledem, wiec trzeba je zatrzymac wczesniej
	private static final LocalDate NAJWCZESNIEJSZE_URODZENIE = LocalDate.of(1900, 1, 1);
	private static final LocalDate NAJPOZNIEJSZA_WAZNOSC = LocalDate.of(9999, 12, 31);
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
		return zapisz(klient);
	}

	@Transactional
	public DaneKlienta edytuj(Long id, DaneRejestracjiKlienta dane) {
		Klient klient = pobierzDoZmiany(id);
		sprawdzDaty(dane);
		klient.zmienDane(dane.imie(), dane.nazwisko(), dane.email(), dane.dataUrodzenia(),
				dane.numerPrawaJazdy(), dane.prawoJazdyOd(), dane.prawoJazdyWazneDo());
		return zapisz(klient);
	}

	@Transactional
	public DaneKlienta ustawBlokade(Long id, boolean zablokowany) {
		Klient klient = pobierzDoZmiany(id);
		klient.ustawBlokade(zablokowany);
		return odwzorujDane(klient);
	}

	public List<DaneKlienta> wyszukaj(String nazwisko) {
		if (nazwisko.isBlank()) {
			throw new NiepoprawneDaneException("Podaj nazwisko klienta.");
		}
		return repozytorium.findByNazwiskoIgnoreCaseOrderById(nazwisko.strip()).stream()
				.map(this::odwzorujDane)
				.toList();
	}

	private Klient pobierzDoZmiany(Long id) {
		return repozytorium.znajdzDoZmiany(id).orElseThrow(() -> utworzBrakKlienta(id));
	}

	private DaneKlienta zapisz(Klient klient) {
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
				.orElseThrow(() -> utworzBrakKlienta(id));
	}

	private BrakZasobuException utworzBrakKlienta(Long id) {
		return new BrakZasobuException("Nie znaleziono klienta o identyfikatorze " + id + ".");
	}

	private void sprawdzZakresDat(DaneRejestracjiKlienta dane) {
		if (dane.dataUrodzenia().isBefore(NAJWCZESNIEJSZE_URODZENIE)) {
			throw new NiepoprawneDaneException("Data urodzenia nie moze byc wczesniejsza niz "
					+ NAJWCZESNIEJSZE_URODZENIE + ".");
		}
		if (dane.prawoJazdyWazneDo().isAfter(NAJPOZNIEJSZA_WAZNOSC)) {
			throw new NiepoprawneDaneException("Data waznosci prawa jazdy nie moze byc pozniejsza niz "
					+ NAJPOZNIEJSZA_WAZNOSC + ".");
		}
	}

	private void sprawdzDaty(DaneRejestracjiKlienta dane) {
		sprawdzZakresDat(dane);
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
