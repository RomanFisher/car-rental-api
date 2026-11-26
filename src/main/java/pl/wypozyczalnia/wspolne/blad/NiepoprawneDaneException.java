package pl.wypozyczalnia.wspolne.blad;

public class NiepoprawneDaneException extends RuntimeException {

	public NiepoprawneDaneException(String komunikat) {
		super(komunikat);
	}

}
