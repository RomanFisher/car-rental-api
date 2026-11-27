package pl.wypozyczalnia.flota.serwis;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import java.util.regex.Pattern;

public record DaneNowegoSamochodu(
		@NotBlank @Size(max = 20) String numerRejestracyjny,
		@NotBlank @Size(max = 100) String marka,
		@NotBlank @Size(max = 100) String model,
		@NotNull Integer rokProdukcji,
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
