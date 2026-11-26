package pl.wypozyczalnia.wspolne.blad;

public class KonfliktException extends RuntimeException {

	public KonfliktException(String komunikat) {
		super(komunikat);
	}

}
