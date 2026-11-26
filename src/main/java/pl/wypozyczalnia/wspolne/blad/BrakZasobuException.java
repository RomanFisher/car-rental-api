package pl.wypozyczalnia.wspolne.blad;

/** Zasob nie istnieje (HTTP 404). */
public class BrakZasobuException extends RuntimeException {

	public BrakZasobuException(String komunikat) {
		super(komunikat);
	}

}
