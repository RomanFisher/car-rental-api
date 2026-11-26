package pl.wypozyczalnia.klienci.web;

import java.util.List;

public record UprawnieniaKlienta(boolean mozeWynajac, List<String> powodyOdmowy) {
}
