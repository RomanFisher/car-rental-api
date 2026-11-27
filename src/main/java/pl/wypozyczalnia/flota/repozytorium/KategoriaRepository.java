package pl.wypozyczalnia.flota.repozytorium;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.wypozyczalnia.flota.model.Kategoria;

public interface KategoriaRepository extends JpaRepository<Kategoria, Long> {

	boolean existsByNazwa(String nazwa);
}
