package pl.wypozyczalnia.wspolne.blad;

/** Dane wejsciowe sa niepoprawne (HTTP 400). */
public class NiepoprawneDaneException extends RuntimeException {

	public NiepoprawneDaneException(String komunikat) {
		super(komunikat);
	}

}
