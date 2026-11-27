package pl.wypozyczalnia.wypozyczenia.repozytorium;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.wypozyczalnia.wypozyczenia.model.StatusWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.model.Wypozyczenie;

public interface WypozyczenieRepository extends JpaRepository<Wypozyczenie, Long> {

	/** Samochody, ktorych nie mozna zarezerwowac w podanym terminie. */
	default Set<Long> znajdzZajeteSamochody(LocalDate dataOd, LocalDate dataDo, LocalDate dzisiaj) {
		return znajdzZajete(dataOd, dataDo, dzisiaj, StatusWypozyczenia.aktywne(), StatusWypozyczenia.WYDANE);
	}

	// Nierownosci terminu sa ostre, bo w dniu zwrotu samochod mozna wydac kolejnemu klientowi.
	// Samochod niezwrocony po terminie jest zajety do czasu zwrotu, bo nie ma go w wypozyczalni.
	@Query("""
			SELECT DISTINCT wypozyczenie.samochodId FROM Wypozyczenie wypozyczenie
			WHERE (wypozyczenie.status IN :aktywne
				AND wypozyczenie.dataOd < :dataDo
				AND wypozyczenie.dataDo > :dataOd)
			OR (wypozyczenie.status = :wydane AND wypozyczenie.dataDo < :dzisiaj)
			""")
	Set<Long> znajdzZajete(
			@Param("dataOd") LocalDate dataOd,
			@Param("dataDo") LocalDate dataDo,
			@Param("dzisiaj") LocalDate dzisiaj,
			@Param("aktywne") Collection<StatusWypozyczenia> aktywne,
			@Param("wydane") StatusWypozyczenia wydane);

}
