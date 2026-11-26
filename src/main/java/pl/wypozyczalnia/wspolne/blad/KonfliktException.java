package pl.wypozyczalnia.wspolne.blad;

/** Operacja koliduje z obecnym stanem: duplikat, zajety termin, zly status (HTTP 409). */
public class KonfliktException extends RuntimeException {

	public KonfliktException(String komunikat) {
		super(komunikat);
	}

}
