package pl.wypozyczalnia.klienci.serwis;

import java.time.LocalDate;

public record DaneKlienta(Long id, String imie, String nazwisko, String email, LocalDate dataUrodzenia,
		String numerPrawaJazdy, LocalDate prawoJazdyOd, LocalDate prawoJazdyWazneDo, boolean zablokowany) {
}
