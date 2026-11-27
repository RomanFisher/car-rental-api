package pl.wypozyczalnia.flota.repozytorium;

import java.math.BigDecimal;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import pl.wypozyczalnia.KonfiguracjaBazyTestowej;
import pl.wypozyczalnia.flota.model.Kategoria;
import pl.wypozyczalnia.flota.model.Samochod;
import pl.wypozyczalnia.flota.model.StatusSamochodu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(KonfiguracjaBazyTestowej.class)
@Transactional
class SamochodRepositoryIT {

	private final KategoriaRepository kategoriaRepository;
	private final SamochodRepository samochodRepository;
	private final EntityManager entityManager;

	@Autowired
	SamochodRepositoryIT(
			KategoriaRepository kategoriaRepository,
			SamochodRepository samochodRepository,
			EntityManager entityManager) {
		this.kategoriaRepository = kategoriaRepository;
		this.samochodRepository = samochodRepository;
		this.entityManager = entityManager;
	}

	@Test
	void zapisujeIOdczytujeSamochod() {
		Kategoria kategoria = zapiszKategorie();

		Samochod samochod = samochodRepository.saveAndFlush(
				new Samochod("LU12345", "Toyota", "Corolla", 2024, kategoria));

		Long identyfikator = samochod.getId();
		entityManager.clear();

		Samochod odczytany = samochodRepository.findById(identyfikator)
				.orElseThrow();

		assertThat(odczytany.getNumerRejestracyjny()).isEqualTo("LU12345");
		assertThat(odczytany.getMarka()).isEqualTo("Toyota");
		assertThat(odczytany.getModel()).isEqualTo("Corolla");
		assertThat(odczytany.getRokProdukcji()).isEqualTo(2024);
		assertThat(odczytany.getStatus()).isEqualTo(StatusSamochodu.DOSTEPNY);
		assertThat(odczytany.getKategoria().getNazwa()).isEqualTo("Ekonomiczna");
		assertThat(odczytany.getKategoria().getStawkaDobowa())
				.isEqualByComparingTo("100.00");
	}

	@Test
	void nieMoznaDodacSamochoduZIstniejacymNumerem() {
		Kategoria kategoria = zapiszKategorie();

		samochodRepository.saveAndFlush(
				new Samochod("LU12345", "Toyota", "Corolla", 2024, kategoria));

		Samochod duplikat = new Samochod(
				"LU12345", "Volkswagen", "Golf", 2023, kategoria);

		assertThatThrownBy(() -> samochodRepository.saveAndFlush(duplikat))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void nieMoznaDodacKategoriiZIstniejacaNazwa() {
		zapiszKategorie();

		Kategoria duplikat = new Kategoria(
				"Ekonomiczna", new BigDecimal("150.00"));

		assertThatThrownBy(() -> kategoriaRepository.saveAndFlush(duplikat))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void nieMoznaDodacKategoriiZUjemnaStawka() {
		Kategoria kategoria = new Kategoria(
				"Ekonomiczna", new BigDecimal("-100.00"));

		assertThatThrownBy(() -> kategoriaRepository.saveAndFlush(kategoria))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void nieMoznaDodacKategoriiZZerowaStawka() {
		Kategoria kategoria = new Kategoria(
				"Ekonomiczna", BigDecimal.ZERO);

		assertThatThrownBy(() -> kategoriaRepository.saveAndFlush(kategoria))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void filtrujeSamochodyPoKategoriiIStatusie() {
		Kategoria kategoria = zapiszKategorie();
		Kategoria premium = kategoriaRepository.saveAndFlush(
				new Kategoria("Premium", new BigDecimal("200.00")));
		Samochod samochod = samochodRepository.saveAndFlush(
				new Samochod("LU12345", "Toyota", "Corolla", 2024, kategoria));

		assertThat(samochodRepository.findByKategoriaIdOrderById(kategoria.getId()))
				.containsExactly(samochod);
		assertThat(samochodRepository.findByKategoriaIdOrderById(premium.getId())).isEmpty();
		assertThat(samochodRepository.findByStatusOrderById(StatusSamochodu.DOSTEPNY))
				.contains(samochod);
		assertThat(samochodRepository.findByKategoriaIdAndStatusOrderById(
				kategoria.getId(), StatusSamochodu.DOSTEPNY)).containsExactly(samochod);
		assertThat(samochodRepository.findByKategoriaIdAndStatusOrderById(
				kategoria.getId(), StatusSamochodu.WYCOFANY)).isEmpty();
		assertThat(samochodRepository.findByKategoriaIdAndStatusOrderById(
				premium.getId(), StatusSamochodu.DOSTEPNY)).isEmpty();
	}

	@Test
	void bazaOdrzucaNieznanyStatusSamochodu() {
		Kategoria kategoria = zapiszKategorie();

		assertThatThrownBy(() -> entityManager.createNativeQuery("""
				INSERT INTO flota.samochod
					(numer_rejestracyjny, marka, model, rok_produkcji, kategoria_id, status)
				VALUES ('LU12345', 'Toyota', 'Corolla', 2024, :kategoriaId, 'NIEZNANY')
				""")
				.setParameter("kategoriaId", kategoria.getId())
				.executeUpdate())
				.hasStackTraceContaining("ck_samochod_status");
	}

	@Test
	void bazaOdrzucaSamochodBezIstniejacejKategorii() {
		assertThatThrownBy(() -> entityManager.createNativeQuery("""
				INSERT INTO flota.samochod
					(numer_rejestracyjny, marka, model, rok_produkcji, kategoria_id)
				VALUES ('LU12345', 'Toyota', 'Corolla', 2024, -1)
				""").executeUpdate())
				.hasStackTraceContaining("fk_samochod_kategoria");
	}

	private Kategoria zapiszKategorie() {
		return kategoriaRepository.saveAndFlush(
				new Kategoria("Ekonomiczna", new BigDecimal("100.00")));
	}
}
