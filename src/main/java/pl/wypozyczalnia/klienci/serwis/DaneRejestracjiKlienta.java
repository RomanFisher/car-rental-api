package pl.wypozyczalnia.klienci.serwis;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Locale;

public record DaneRejestracjiKlienta(
		@NotBlank @Size(max = MAKSYMALNA_DLUGOSC) String imie,
		@NotBlank @Size(max = MAKSYMALNA_DLUGOSC) String nazwisko,
		@NotBlank @Email @Size(max = MAKSYMALNA_DLUGOSC) String email,
		@NotNull LocalDate dataUrodzenia,
		@NotBlank @Size(max = MAKSYMALNA_DLUGOSC) String numerPrawaJazdy,
		@NotNull LocalDate prawoJazdyOd,
		@NotNull LocalDate prawoJazdyWazneDo) {

	private static final int MAKSYMALNA_DLUGOSC = 255;

	public DaneRejestracjiKlienta {
		imie = imie == null ? null : imie.strip();
		nazwisko = nazwisko == null ? null : nazwisko.strip();
		email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
		numerPrawaJazdy = numerPrawaJazdy == null ? null : numerPrawaJazdy.strip().toUpperCase(Locale.ROOT);
	}

}
