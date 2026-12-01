package pl.wypozyczalnia.wypozyczenia.serwis.cena;

import java.math.BigDecimal;

/**
 * Sposob liczenia ceny od okreslonej dlugosci wypozyczenia. Obowiazuje strategia z najwyzszym
 * progiem, ktory miesci sie w liczbie dob, wiec nowy prog to tylko nowa klasa.
 */
public interface StrategiaCeny {

	long podajMinimalnaLiczbeDob();

	BigDecimal obliczCene(BigDecimal stawkaDobowa, long liczbaDob);

}
