package pl.wypozyczalnia.flota.serwis;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import java.util.regex.Pattern;

public record DaneNowegoSamochodu(
		@Schema(description = "Unikalny numer po usunieciu bialych znakow i zmianie wielkosci liter.",
				example = "lu 12345")
		@NotBlank @Size(max = 20) String numerRejestracyjny,
		@Schema(example = "Toyota")
		@NotBlank @Size(max = 100) String marka,
		@Schema(example = "Yaris")
		@NotBlank @Size(max = 100) String model,
		@Schema(description = "Od 1990 do roku nastepnego po biezacym wlacznie.", example = "2024")
		@NotNull Integer rokProdukcji,
		@Schema(description = "Identyfikator istniejacej kategorii.", example = "1")
		@NotNull @Positive Long kategoriaId) {

	private static final Pattern BIALE_ZNAKI = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

	public DaneNowegoSamochodu {
		if (numerRejestracyjny != null) {
			numerRejestracyjny = BIALE_ZNAKI.matcher(numerRejestracyjny)
					.replaceAll("")
					.toUpperCase(Locale.ROOT);
		}
		marka = marka == null ? null : marka.strip();
		model = model == null ? null : model.strip();
	}
}
