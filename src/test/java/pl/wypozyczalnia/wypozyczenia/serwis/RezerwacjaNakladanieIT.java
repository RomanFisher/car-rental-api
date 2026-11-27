package pl.wypozyczalnia.wypozyczenia.serwis;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;
import pl.wypozyczalnia.flota.api.DaneSamochodu;
import pl.wypozyczalnia.flota.api.KatalogSamochodow;
import pl.wypozyczalnia.klienci.api.WeryfikacjaKlientow;
import pl.wypozyczalnia.klienci.api.WynikWeryfikacji;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;

// Atrapa dostepnosci udaje dwie rownolegle rezerwacje: obie "widza" wolny termin.
@SpringBootTest
@Import(KonfiguracjaBazyTestowej.class)
@Transactional
class RezerwacjaNakladanieIT {

	@Autowired
	private RezerwacjaService serwis;

	@Autowired
	private Clock zegar;

	@MockitoBean
	private DostepnoscService dostepnosc;

	@MockitoBean
	private KatalogSamochodow katalog;

	@MockitoBean
	private WeryfikacjaKlientow weryfikacja;

	@Test
	void bazaNiePozwalaZapisacDrugiejRezerwacjiTegoTerminu() {
		LocalDate od = LocalDate.now(zegar).plusDays(10);
		LocalDate dataDo = od.plusDays(2);
		when(katalog.znajdz(901L)).thenReturn(Optional.of(
				new DaneSamochodu(901L, "W3RACE", "Toyota", "Yaris", BigDecimal.TEN, true)));
		when(weryfikacja.sprawdz(1L, od, dataDo)).thenReturn(new WynikWeryfikacji(true, List.of()));
		DaneRezerwacji dane = new DaneRezerwacji(1L, 901L, od, dataDo);
		serwis.zarezerwuj(dane);

		assertThatThrownBy(() -> serwis.zarezerwuj(dane))
				.isInstanceOf(KonfliktException.class)
				.hasMessage("Samochod jest juz zajety w tym terminie.");
	}

}
