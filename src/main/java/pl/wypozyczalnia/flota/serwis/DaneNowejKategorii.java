package pl.wypozyczalnia.flota.serwis;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record DaneNowejKategorii(
		@Schema(description = "Unikalna nazwa kategorii, do 100 znakow po przycieciu.", example = "Ekonomiczna")
		@NotBlank @Size(max = 100) String nazwa,
		@Schema(description = "Dodatnia stawka dobowa z maksymalnie dwoma miejscami po przecinku.",
				example = "125.50")
		@NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal stawkaDobowa) {

	public DaneNowejKategorii {
		nazwa = nazwa == null ? null : nazwa.strip();
	}
}
