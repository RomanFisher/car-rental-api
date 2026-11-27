package pl.wypozyczalnia.flota.serwis;

import pl.wypozyczalnia.flota.model.StatusSamochodu;

public record DaneSamochoduFloty(Long id, String numerRejestracyjny, String marka, String model,
		int rokProdukcji, Long kategoriaId, StatusSamochodu status) {
}
