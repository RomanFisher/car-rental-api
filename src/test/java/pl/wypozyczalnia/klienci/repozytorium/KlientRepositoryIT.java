package pl.wypozyczalnia.klienci.repozytorium;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import pl.wypozyczalnia.KonfiguracjaBazyTestowej;
import pl.wypozyczalnia.klienci.model.Klient;

@SpringBootTest
@Import(KonfiguracjaBazyTestowej.class)
@Transactional
class KlientRepositoryIT {

	@Autowired
	private KlientRepository repozytorium;

	@Autowired
	private EntityManager menedzerEncji;

	@Test
	void zapisujeIOdczytujeWszystkiePolaKlienta() {
		Klient zapisany = repozytorium.saveAndFlush(utworzKlienta("klient@example.test", "TEST-001"));
		Long id = zapisany.getId();
		assertThat(id).isNotNull();
		menedzerEncji.clear();

		Klient odczytany = repozytorium.findById(id).orElseThrow();

		assertThat(odczytany).isNotSameAs(zapisany);
		assertThat(odczytany.getId()).isEqualTo(id);
		assertThat(odczytany.getImie()).isEqualTo("Ada");
		assertThat(odczytany.getNazwisko()).isEqualTo("Przykladowa");
		assertThat(odczytany.getEmail()).isEqualTo("klient@example.test");
		assertThat(odczytany.getDataUrodzenia()).isEqualTo(LocalDate.of(1995, 4, 12));
		assertThat(odczytany.getNumerPrawaJazdy()).isEqualTo("TEST-001");
		assertThat(odczytany.getPrawoJazdyOd()).isEqualTo(LocalDate.of(2015, 6, 10));
		assertThat(odczytany.getPrawoJazdyWazneDo()).isEqualTo(LocalDate.of(2030, 6, 10));
		assertThat(odczytany.isZablokowany()).isFalse();
	}

	@Test
	void odrzucaPowtorzonyEmail() {
		repozytorium.saveAndFlush(utworzKlienta("klient@example.test", "TEST-001"));
		Klient duplikat = utworzKlienta("klient@example.test", "TEST-002");

		assertThatThrownBy(() -> repozytorium.saveAndFlush(duplikat))
				.isInstanceOf(DataIntegrityViolationException.class)
				.cause()
				.isInstanceOfSatisfying(ConstraintViolationException.class, wyjatek ->
						assertThat(wyjatek.getConstraintName()).isEqualTo("uq_klient_email"));
	}

	@Test
	void odrzucaPowtorzonyNumerPrawaJazdy() {
		repozytorium.saveAndFlush(utworzKlienta("klient@example.test", "TEST-001"));
		Klient duplikat = utworzKlienta("inny.klient@example.test", "TEST-001");

		assertThatThrownBy(() -> repozytorium.saveAndFlush(duplikat))
				.isInstanceOf(DataIntegrityViolationException.class)
				.cause()
				.isInstanceOfSatisfying(ConstraintViolationException.class, wyjatek ->
						assertThat(wyjatek.getConstraintName())
								.isEqualTo("uq_klient_numer_prawa_jazdy"));
	}

	private Klient utworzKlienta(String email, String numerPrawaJazdy) {
		return new Klient("Ada", "Przykladowa", email, LocalDate.of(1995, 4, 12),
				numerPrawaJazdy, LocalDate.of(2015, 6, 10), LocalDate.of(2030, 6, 10));
	}

}
