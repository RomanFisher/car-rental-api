package pl.wypozyczalnia.klienci.serwis;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Locale;

public record DaneRejestracjiKlienta(
		@Schema(example = "Ada")
		@NotBlank @Size(max = MAKSYMALNA_DLUGOSC) String imie,
		@Schema(example = "Przykladowa")
		@NotBlank @Size(max = MAKSYMALNA_DLUGOSC) String nazwisko,
		@Schema(example = "ada@example.test")
		@NotBlank @Email @Size(max = MAKSYMALNA_DLUGOSC) String email,
		@Schema(example = "1995-04-12")
		@NotNull LocalDate dataUrodzenia,
		@Schema(example = "TEST-K6-001")
		@NotBlank @Size(max = MAKSYMALNA_DLUGOSC) String numerPrawaJazdy,
		@Schema(example = "2015-06-10")
		@NotNull LocalDate prawoJazdyOd,
		@Schema(example = "2030-06-10")
		@NotNull LocalDate prawoJazdyWazneDo) {

	private static final int MAKSYMALNA_DLUGOSC = 255;

	public DaneRejestracjiKlienta {
		imie = imie == null ? null : imie.strip();
		nazwisko = nazwisko == null ? null : nazwisko.strip();
		email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
		numerPrawaJazdy = numerPrawaJazdy == null ? null : numerPrawaJazdy.strip().toUpperCase(Locale.ROOT);
	}

}
