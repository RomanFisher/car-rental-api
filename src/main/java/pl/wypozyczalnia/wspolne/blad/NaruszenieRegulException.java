package pl.wypozyczalnia.wspolne.blad;

import java.util.List;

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
