package pl.wypozyczalnia.wypozyczenia.model;

import java.util.Set;

public enum StatusWypozyczenia {

	REZERWACJA,
	WYDANE,
	ZAKONCZONE,
	ANULOWANE;

	/** Statusy, w ktorych wypozyczenie zajmuje samochod w swoim terminie. */
	public static Set<StatusWypozyczenia> aktywne() {
		return Set.of(REZERWACJA, WYDANE);
	}

}
