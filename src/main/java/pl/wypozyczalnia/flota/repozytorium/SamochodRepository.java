package pl.wypozyczalnia.flota.repozytorium;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.wypozyczalnia.flota.model.Samochod;
import pl.wypozyczalnia.flota.model.StatusSamochodu;

import java.util.List;

public interface SamochodRepository extends JpaRepository<Samochod, Long> {

	boolean existsByNumerRejestracyjny(String numerRejestracyjny);

	List<Samochod> findByKategoriaIdOrderById(Long kategoriaId);

	List<Samochod> findByStatusOrderById(StatusSamochodu status);

	List<Samochod> findByKategoriaIdAndStatusOrderById(Long kategoriaId, StatusSamochodu status);
}
