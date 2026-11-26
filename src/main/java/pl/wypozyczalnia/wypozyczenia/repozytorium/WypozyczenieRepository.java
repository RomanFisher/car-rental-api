package pl.wypozyczalnia.wypozyczenia.repozytorium;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.wypozyczalnia.wypozyczenia.model.StatusWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.model.Wypozyczenie;

public interface WypozyczenieRepository extends JpaRepository<Wypozyczenie, Long> {

	default List<Wypozyczenie> znajdzAktywneWTerminie(Long samochodId, LocalDate dataOd, LocalDate dataDo) {
		return znajdzNakladajaceSie(samochodId, dataOd, dataDo, StatusWypozyczenia.aktywne());
	}

	// Nierownosci sa ostre, bo w dniu zwrotu samochod mozna wydac kolejnemu klientowi.
	@Query("""
			SELECT wypozyczenie FROM Wypozyczenie wypozyczenie
			WHERE wypozyczenie.samochodId = :samochodId
			AND wypozyczenie.status IN :statusy
			AND wypozyczenie.dataOd < :dataDo
			AND wypozyczenie.dataDo > :dataOd
			""")
	List<Wypozyczenie> znajdzNakladajaceSie(
			@Param("samochodId") Long samochodId,
			@Param("dataOd") LocalDate dataOd,
			@Param("dataDo") LocalDate dataDo,
			@Param("statusy") Collection<StatusWypozyczenia> statusy);

}
