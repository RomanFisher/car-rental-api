package pl.wypozyczalnia.flota.api;

import java.math.BigDecimal;

/**
 * Dane samochodu udostepniane poza modul floty.
 *
 * @param dostepny czy samochod mozna wynajmowac (nie jest w serwisie ani wycofany);
 *                 zajetosc w konkretnym terminie sprawdza modul wypozyczen
 */
public record DaneSamochodu(
		Long id,
		String numerRejestracyjny,
		String marka,
		String model,
		BigDecimal stawkaDobowa,
		boolean dostepny) {
}
