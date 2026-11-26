package pl.wypozyczalnia.klienci.repozytorium;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.wypozyczalnia.klienci.model.Klient;

public interface KlientRepository extends JpaRepository<Klient, Long> {

	List<Klient> findByNazwiskoIgnoreCaseOrderById(String nazwisko);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT klient FROM Klient klient WHERE klient.id = :id")
	Optional<Klient> znajdzDoZmiany(@Param("id") Long id);

}
