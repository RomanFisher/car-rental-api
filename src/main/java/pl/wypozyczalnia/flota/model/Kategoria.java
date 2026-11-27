package pl.wypozyczalnia.flota.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "kategoria", schema = "flota")
public class Kategoria {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 100)
	private String nazwa;

	@Column(name = "stawka_dobowa", nullable = false, precision = 10, scale = 2)
	private BigDecimal stawkaDobowa;

	protected Kategoria() {
	}

	public Kategoria(String nazwa, BigDecimal stawkaDobowa) {
		this.nazwa = nazwa;
		this.stawkaDobowa = stawkaDobowa;
	}

	public Long getId() {
		return id;
	}

	public String getNazwa() {
		return nazwa;
	}

	public BigDecimal getStawkaDobowa() {
		return stawkaDobowa;
	}
}
