package pl.wypozyczalnia.flota.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;

@Entity
@Table(name = "samochod", schema = "flota")
public class Samochod {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "numer_rejestracyjny", nullable = false, unique = true, length = 20)
	private String numerRejestracyjny;

	@Column(nullable = false, length = 100)
	private String marka;

	@Column(nullable = false, length = 100)
	private String model;

	@Column(name = "rok_produkcji", nullable = false)
	private int rokProdukcji;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "kategoria_id", nullable = false)
	private Kategoria kategoria;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private StatusSamochodu status;

	protected Samochod() {
	}

	public Samochod(
			String numerRejestracyjny,
			String marka,
			String model,
			int rokProdukcji,
			Kategoria kategoria) {
		this.numerRejestracyjny = numerRejestracyjny;
		this.marka = marka;
		this.model = model;
		this.rokProdukcji = rokProdukcji;
		this.kategoria = kategoria;
		this.status = StatusSamochodu.DOSTEPNY;
	}

	public void zmienStatus(StatusSamochodu nowyStatus) {
		if (status == StatusSamochodu.WYCOFANY && nowyStatus != StatusSamochodu.WYCOFANY) {
			throw new KonfliktException("Nie mozna zmienic statusu wycofanego samochodu.");
		}
		this.status = nowyStatus;
	}

	public Long getId() {
		return id;
	}

	public String getNumerRejestracyjny() {
		return numerRejestracyjny;
	}

	public String getMarka() {
		return marka;
	}

	public String getModel() {
		return model;
	}

	public int getRokProdukcji() {
		return rokProdukcji;
	}

	public Kategoria getKategoria() {
		return kategoria;
	}

	public StatusSamochodu getStatus() {
		return status;
	}
}
