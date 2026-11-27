package pl.wypozyczalnia.flota.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import pl.wypozyczalnia.flota.model.StatusSamochodu;

public record ZmianaStatusuSamochodu(
		@Schema(description = "Docelowy status samochodu.", example = "W_SERWISIE")
		@NotNull StatusSamochodu status) {
}
