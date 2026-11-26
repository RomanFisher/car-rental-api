package pl.wypozyczalnia.klienci.repozytorium;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.wypozyczalnia.klienci.model.Klient;

public interface KlientRepository extends JpaRepository<Klient, Long> {
}
