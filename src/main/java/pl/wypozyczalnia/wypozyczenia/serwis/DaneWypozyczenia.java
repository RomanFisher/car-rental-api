package pl.wypozyczalnia.wypozyczenia.serwis;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import pl.wypozyczalnia.wypozyczenia.model.StatusWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.model.Wypozyczenie;

public record DaneWypozyczenia(Long id, Long klientId, Long samochodId, LocalDate dataOd, LocalDate dataDo,
		LocalDate dataZwrotu, StatusWypozyczenia status, BigDecimal cenaPlanowana, BigDecimal kara,
		Instant utworzono) {

	static DaneWypozyczenia odwzoruj(Wypozyczenie wypozyczenie) {
		return new DaneWypozyczenia(wypozyczenie.getId(), wypozyczenie.getKlientId(),
				wypozyczenie.getSamochodId(), wypozyczenie.getDataOd(), wypozyczenie.getDataDo(),
				wypozyczenie.getDataZwrotu(), wypozyczenie.getStatus(), wypozyczenie.getCenaPlanowana(),
				wypozyczenie.getKara(), wypozyczenie.getUtworzono());
	}

}
