package pl.wypozyczalnia.flota.repozytorium;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.wypozyczalnia.flota.model.Samochod;
import pl.wypozyczalnia.flota.model.StatusSamochodu;

public interface SamochodRepository extends JpaRepository<Samochod, Long> {

	boolean existsByNumerRejestracyjny(String numerRejestracyjny);

	List<Samochod> findByKategoriaIdOrderById(Long kategoriaId);

	@EntityGraph(attributePaths = "kategoria")
	List<Samochod> findByStatusOrderById(StatusSamochodu status);

	List<Samochod> findByKategoriaIdAndStatusOrderById(Long kategoriaId, StatusSamochodu status);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT samochod FROM Samochod samochod WHERE samochod.id = :id")
	Optional<Samochod> znajdzDoZmiany(@Param("id") Long id);
}
