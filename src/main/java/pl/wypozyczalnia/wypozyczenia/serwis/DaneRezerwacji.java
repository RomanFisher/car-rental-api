package pl.wypozyczalnia.wypozyczenia.serwis;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record DaneRezerwacji(
		@Schema(example = "1")
		@NotNull @Positive Long klientId,
		@Schema(example = "1")
		@NotNull @Positive Long samochodId,
		@Schema(example = "2029-05-10")
		@NotNull LocalDate dataOd,
		@Schema(example = "2029-05-17")
		@NotNull LocalDate dataDo) {
}
