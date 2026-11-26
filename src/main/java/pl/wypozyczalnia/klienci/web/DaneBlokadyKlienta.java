package pl.wypozyczalnia.klienci.web;

import jakarta.validation.constraints.NotNull;

public record DaneBlokadyKlienta(@NotNull Boolean zablokowany) {
}
