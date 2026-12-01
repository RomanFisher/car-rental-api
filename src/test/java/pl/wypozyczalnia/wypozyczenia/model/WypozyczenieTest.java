package pl.wypozyczalnia.wypozyczenia.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;

class WypozyczenieTest {

	private static final LocalDate OD = LocalDate.of(2029, 5, 10);
	private static final LocalDate DO = LocalDate.of(2029, 5, 13);
	private static final BigDecimal KARA = new BigDecimal("150.00");

	@Test
	void rezerwacjaPrzechodziPrzezWydanieDoZakonczenia() {
		Wypozyczenie wypozyczenie = utworzRezerwacje();

		wypozyczenie.wydaj(OD);
		assertThat(wypozyczenie.getStatus()).isEqualTo(StatusWypozyczenia.WYDANE);

		wypozyczenie.zwroc(DO.plusDays(1), KARA);
		assertThat(wypozyczenie.getStatus()).isEqualTo(StatusWypozyczenia.ZAKONCZONE);
		assertThat(wypozyczenie.getDataZwrotu()).isEqualTo(DO.plusDays(1));
		assertThat(wypozyczenie.getKara()).isEqualTo(KARA);
	}

	@Test
	void rezerwacjeMoznaAnulowac() {
		Wypozyczenie wypozyczenie = utworzRezerwacje();

		wypozyczenie.anuluj();

		assertThat(wypozyczenie.getStatus()).isEqualTo(StatusWypozyczenia.ANULOWANE);
	}

	@ParameterizedTest
	@CsvSource({
			"WYDANE, wydanie",
			"ZAKONCZONE, wydanie",
			"ANULOWANE, wydanie",
			"REZERWACJA, zwrot",
			"ZAKONCZONE, zwrot",
			"ANULOWANE, zwrot",
			"WYDANE, anulowanie",
			"ZAKONCZONE, anulowanie",
			"ANULOWANE, anulowanie"
	})
	void odrzucaNiedozwolonePrzejscie(StatusWypozyczenia status, String operacja) {
		Wypozyczenie wypozyczenie = utworzWStatusie(status);

		assertThatThrownBy(() -> wybierzOperacje(operacja).accept(wypozyczenie))
				.isInstanceOf(KonfliktException.class);
		assertThat(wypozyczenie.getStatus()).isEqualTo(status);
	}

	@ParameterizedTest
	@CsvSource({"2029-05-09", "2029-05-13", "2029-05-20"})
	void nieWydajeSamochoduPozaTerminem(LocalDate dzien) {
		Wypozyczenie wypozyczenie = utworzRezerwacje();

		assertThatThrownBy(() -> wypozyczenie.wydaj(dzien)).isInstanceOf(KonfliktException.class);
		assertThat(wypozyczenie.getStatus()).isEqualTo(StatusWypozyczenia.REZERWACJA);
	}

	@Test
	void wydajeSamochodJeszczeWOstatnimDniuPrzedZwrotem() {
		Wypozyczenie wypozyczenie = utworzRezerwacje();

		wypozyczenie.wydaj(DO.minusDays(1));

		assertThat(wypozyczenie.getStatus()).isEqualTo(StatusWypozyczenia.WYDANE);
	}

	private Wypozyczenie utworzRezerwacje() {
		Instant utworzono = Instant.parse("2029-05-01T10:00:00Z");
		return new Wypozyczenie(1L, 7L, OD, DO, new BigDecimal("300.00"), utworzono);
	}

	private Wypozyczenie utworzWStatusie(StatusWypozyczenia status) {
		Wypozyczenie wypozyczenie = utworzRezerwacje();
		if (status == StatusWypozyczenia.ANULOWANE) {
			wypozyczenie.anuluj();
		}
		if (status == StatusWypozyczenia.WYDANE || status == StatusWypozyczenia.ZAKONCZONE) {
			wypozyczenie.wydaj(OD);
		}
		if (status == StatusWypozyczenia.ZAKONCZONE) {
			wypozyczenie.zwroc(DO, BigDecimal.ZERO);
		}
		return wypozyczenie;
	}

	private Consumer<Wypozyczenie> wybierzOperacje(String nazwa) {
		return switch (nazwa) {
			case "wydanie" -> wypozyczenie -> wypozyczenie.wydaj(OD);
			case "zwrot" -> wypozyczenie -> wypozyczenie.zwroc(DO, BigDecimal.ZERO);
			default -> Wypozyczenie::anuluj;
		};
	}

}
