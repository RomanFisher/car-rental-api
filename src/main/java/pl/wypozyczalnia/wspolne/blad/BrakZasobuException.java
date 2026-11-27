package pl.wypozyczalnia.wspolne.blad;

public class BrakZasobuException extends RuntimeException {

	public BrakZasobuException(String komunikat) {
		super(komunikat);
	}

}
