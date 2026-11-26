package pl.wypozyczalnia.wspolne.blad;

import java.util.List;

/** Dane sa poprawne, ale reguly biznesowe nie pozwalaja na operacje (HTTP 422). */
public class NaruszenieRegulException extends RuntimeException {

	private final transient List<String> powody;

	public NaruszenieRegulException(String komunikat, List<String> powody) {
		super(komunikat);
		this.powody = List.copyOf(powody);
	}

	public List<String> getPowody() {
		return powody;
	}

}
