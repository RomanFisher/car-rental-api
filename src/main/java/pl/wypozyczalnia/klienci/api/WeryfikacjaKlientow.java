package pl.wypozyczalnia.klienci.api;

import java.time.LocalDate;

/**
 * Sprawdzenie, czy klient moze wynajac samochod. Implementuje modul klientow.
 */
public interface WeryfikacjaKlientow {

	WynikWeryfikacji sprawdz(Long klientId, LocalDate dataRozpoczecia, LocalDate dataZwrotu);

}
