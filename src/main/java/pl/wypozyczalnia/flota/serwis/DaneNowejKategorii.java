package pl.wypozyczalnia.flota.serwis;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record DaneNowejKategorii(
		@NotBlank @Size(max = 100) String nazwa,
		@NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal stawkaDobowa) {

	public DaneNowejKategorii {
		nazwa = nazwa == null ? null : nazwa.strip();
	}
}
