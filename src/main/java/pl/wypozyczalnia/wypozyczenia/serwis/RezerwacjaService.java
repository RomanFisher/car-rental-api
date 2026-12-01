package pl.wypozyczalnia.wypozyczenia.serwis;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import pl.wypozyczalnia.flota.api.DaneSamochodu;
import pl.wypozyczalnia.flota.api.KatalogSamochodow;
import pl.wypozyczalnia.klienci.api.WeryfikacjaKlientow;
import pl.wypozyczalnia.klienci.api.WynikWeryfikacji;
import pl.wypozyczalnia.wspolne.blad.BrakZasobuException;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;
import pl.wypozyczalnia.wspolne.blad.NaruszenieRegulException;
import pl.wypozyczalnia.wspolne.blad.NiepoprawneDaneException;
import pl.wypozyczalnia.wypozyczenia.model.Wypozyczenie;
import pl.wypozyczalnia.wypozyczenia.repozytorium.WypozyczenieRepository;
import pl.wypozyczalnia.wypozyczenia.serwis.cena.KalkulatorCeny;

@Service
public class RezerwacjaService {

	// kod PostgreSQL dla naruszenia ograniczenia EXCLUDE, ktorego Hibernate nie rozpoznaje z nazwy
	private static final String NAKLADAJACE_SIE_TERMINY = "23P01";
	// najwieksza kwota, ktora miesci sie w kolumnie cena_planowana NUMERIC(10, 2)
	private static final BigDecimal MAKSYMALNA_CENA = new BigDecimal("99999999.99");
	private static final String ZAJETY_TERMIN = "Samochod jest juz zajety w tym terminie.";

	private final KatalogSamochodow katalog;
	private final WeryfikacjaKlientow weryfikacja;
	private final DostepnoscService dostepnosc;
	private final KalkulatorCeny kalkulator;
	private final WypozyczenieRepository repozytorium;
	private final Clock zegar;

	public RezerwacjaService(KatalogSamochodow katalog, WeryfikacjaKlientow weryfikacja,
			DostepnoscService dostepnosc, KalkulatorCeny kalkulator, WypozyczenieRepository repozytorium,
			Clock zegar) {
		this.katalog = katalog;
		this.weryfikacja = weryfikacja;
		this.dostepnosc = dostepnosc;
		this.kalkulator = kalkulator;
		this.repozytorium = repozytorium;
		this.zegar = zegar;
	}

	public DaneWypozyczenia zarezerwuj(DaneRezerwacji dane) {
		TerminWypozyczenia termin = new TerminWypozyczenia(dane.dataOd(), dane.dataDo());
		termin.sprawdz(LocalDate.now(zegar));
		DaneSamochodu samochod = pobierzWolnySamochod(dane.samochodId(), termin);
		sprawdzKlienta(dane.klientId(), termin);
		BigDecimal cena = obliczCene(samochod, termin);
		Instant utworzono = zegar.instant().truncatedTo(ChronoUnit.MICROS);
		return zapisz(new Wypozyczenie(dane.klientId(), samochod.id(), termin.dataOd(), termin.dataDo(),
				cena, utworzono));
	}

	private BigDecimal obliczCene(DaneSamochodu samochod, TerminWypozyczenia termin) {
		BigDecimal cena = kalkulator.obliczCene(samochod.stawkaDobowa(), termin.dataOd(), termin.dataDo());
		if (cena.compareTo(MAKSYMALNA_CENA) > 0) {
			throw new NiepoprawneDaneException("Cena wypozyczenia przekracza dopuszczalna kwote.");
		}
		return cena;
	}

	private DaneSamochodu pobierzWolnySamochod(Long samochodId, TerminWypozyczenia termin) {
		DaneSamochodu samochod = katalog.znajdz(samochodId)
				.orElseThrow(() -> new BrakZasobuException(
						"Nie znaleziono samochodu o identyfikatorze " + samochodId + "."));
		if (!samochod.dostepny()) {
			throw new KonfliktException("Samochod nie jest dostepny do wynajmu.");
		}
		if (dostepnosc.czyZajety(samochodId, termin)) {
			throw new KonfliktException(ZAJETY_TERMIN);
		}
		return samochod;
	}

	private void sprawdzKlienta(Long klientId, TerminWypozyczenia termin) {
		WynikWeryfikacji wynik = weryfikacja.sprawdz(klientId, termin.dataOd(), termin.dataDo());
		if (!wynik.klientIstnieje()) {
			throw new BrakZasobuException("Nie znaleziono klienta o identyfikatorze " + klientId + ".");
		}
		if (!wynik.mozeWynajac()) {
			throw new NaruszenieRegulException("Klient nie spelnia warunkow wynajmu.",
					wynik.powodyOdmowy());
		}
	}

	// Rownolegla rezerwacja mogla zajac termin po sprawdzeniu, wtedy odrzuca ja ograniczenie bazy.
	private DaneWypozyczenia zapisz(Wypozyczenie wypozyczenie) {
		try {
			return DaneWypozyczenia.odwzoruj(repozytorium.saveAndFlush(wypozyczenie));
		} catch (DataIntegrityViolationException wyjatek) {
			if (wyjatek.getMostSpecificCause() instanceof SQLException blad
					&& NAKLADAJACE_SIE_TERMINY.equals(blad.getSQLState())) {
				throw new KonfliktException(ZAJETY_TERMIN);
			}
			throw wyjatek;
		}
	}

}
