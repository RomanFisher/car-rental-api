package pl.wypozyczalnia.flota.web;

import jakarta.validation.constraints.NotNull;
import pl.wypozyczalnia.flota.model.StatusSamochodu;

public record ZmianaStatusuSamochodu(@NotNull StatusSamochodu status) {
}
