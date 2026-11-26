package pl.wypozyczalnia.klienci.api;

import java.util.List;

public record WynikWeryfikacji(boolean klientIstnieje, List<String> powodyOdmowy) {

	public WynikWeryfikacji {
		powodyOdmowy = List.copyOf(powodyOdmowy);
	}

	public boolean mozeWynajac() {
		return klientIstnieje && powodyOdmowy.isEmpty();
	}

}
