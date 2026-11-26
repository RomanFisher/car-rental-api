package pl.wypozyczalnia.klienci.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(schema = "klienci", name = "klient")
public class Klient {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String imie;

	@Column(nullable = false)
	private String nazwisko;

	@Column(nullable = false)
	private String email;

	@Column(name = "data_urodzenia", nullable = false)
	private LocalDate dataUrodzenia;

	@Column(name = "numer_prawa_jazdy", nullable = false)
	private String numerPrawaJazdy;

	@Column(name = "prawo_jazdy_od", nullable = false)
	private LocalDate prawoJazdyOd;

	@Column(name = "prawo_jazdy_wazne_do", nullable = false)
	private LocalDate prawoJazdyWazneDo;

	@Column(nullable = false)
	private boolean zablokowany;

	protected Klient() {
	}

	public Klient(String imie, String nazwisko, String email, LocalDate dataUrodzenia,
			String numerPrawaJazdy, LocalDate prawoJazdyOd, LocalDate prawoJazdyWazneDo) {
		zmienDane(imie, nazwisko, email, dataUrodzenia, numerPrawaJazdy, prawoJazdyOd, prawoJazdyWazneDo);
	}

	public void zmienDane(String imie, String nazwisko, String email, LocalDate dataUrodzenia,
			String numerPrawaJazdy, LocalDate prawoJazdyOd, LocalDate prawoJazdyWazneDo) {
		this.imie = imie;
		this.nazwisko = nazwisko;
		this.email = email;
		this.dataUrodzenia = dataUrodzenia;
		this.numerPrawaJazdy = numerPrawaJazdy;
		this.prawoJazdyOd = prawoJazdyOd;
		this.prawoJazdyWazneDo = prawoJazdyWazneDo;
	}

	public void ustawBlokade(boolean zablokowany) {
		this.zablokowany = zablokowany;
	}

	public Long getId() {
		return id;
	}

	public String getImie() {
		return imie;
	}

	public String getNazwisko() {
		return nazwisko;
	}

	public String getEmail() {
		return email;
	}

	public LocalDate getDataUrodzenia() {
		return dataUrodzenia;
	}

	public String getNumerPrawaJazdy() {
		return numerPrawaJazdy;
	}

	public LocalDate getPrawoJazdyOd() {
		return prawoJazdyOd;
	}

	public LocalDate getPrawoJazdyWazneDo() {
		return prawoJazdyWazneDo;
	}

	public boolean isZablokowany() {
		return zablokowany;
	}

}
