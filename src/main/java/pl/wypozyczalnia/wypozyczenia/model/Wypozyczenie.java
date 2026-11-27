package pl.wypozyczalnia.wypozyczenia.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import pl.wypozyczalnia.wspolne.blad.KonfliktException;

@Entity
@Table(schema = "wypozyczenia", name = "wypozyczenie")
public class Wypozyczenie {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "klient_id", nullable = false)
	private Long klientId;

	@Column(name = "samochod_id", nullable = false)
	private Long samochodId;

	@Column(name = "data_od", nullable = false)
	private LocalDate dataOd;

	@Column(name = "data_do", nullable = false)
	private LocalDate dataDo;

	@Column(name = "data_zwrotu")
	private LocalDate dataZwrotu;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private StatusWypozyczenia status;

	@Column(name = "cena_planowana", nullable = false, precision = 10, scale = 2)
	private BigDecimal cenaPlanowana;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal kara;

	@Column(nullable = false)
	private Instant utworzono;

	protected Wypozyczenie() {
	}

	/** Nowe wypozyczenie jest zawsze rezerwacja bez zwrotu i bez kary. */
	public Wypozyczenie(Long klientId, Long samochodId, LocalDate dataOd, LocalDate dataDo,
			BigDecimal cenaPlanowana, Instant utworzono) {
		this.klientId = klientId;
		this.samochodId = samochodId;
		this.dataOd = dataOd;
		this.dataDo = dataDo;
		this.cenaPlanowana = cenaPlanowana;
		this.utworzono = utworzono;
		this.status = StatusWypozyczenia.REZERWACJA;
		this.kara = BigDecimal.ZERO.setScale(2);
	}

	/** Samochod wydaje sie w trakcie zarezerwowanego terminu, przed dniem zwrotu. */
	public void wydaj(LocalDate dzisiaj) {
		wymagajStatusu(StatusWypozyczenia.REZERWACJA);
		if (dzisiaj.isBefore(dataOd) || !dzisiaj.isBefore(dataDo)) {
			throw new KonfliktException(
					"Samochod mozna wydac od " + dataOd + " do dnia przed " + dataDo + ".");
		}
		status = StatusWypozyczenia.WYDANE;
	}

	public void zwroc(LocalDate dzienZwrotu, BigDecimal naliczonaKara) {
		wymagajStatusu(StatusWypozyczenia.WYDANE);
		status = StatusWypozyczenia.ZAKONCZONE;
		dataZwrotu = dzienZwrotu;
		kara = naliczonaKara;
	}

	public void anuluj() {
		wymagajStatusu(StatusWypozyczenia.REZERWACJA);
		status = StatusWypozyczenia.ANULOWANE;
	}

	private void wymagajStatusu(StatusWypozyczenia wymagany) {
		if (status != wymagany) {
			throw new KonfliktException(
					"Operacja niedozwolona dla wypozyczenia w statusie " + status + ".");
		}
	}

	public Long getId() {
		return id;
	}

	public Long getKlientId() {
		return klientId;
	}

	public Long getSamochodId() {
		return samochodId;
	}

	public LocalDate getDataOd() {
		return dataOd;
	}

	public LocalDate getDataDo() {
		return dataDo;
	}

	public LocalDate getDataZwrotu() {
		return dataZwrotu;
	}

	public StatusWypozyczenia getStatus() {
		return status;
	}

	public BigDecimal getCenaPlanowana() {
		return cenaPlanowana;
	}

	public BigDecimal getKara() {
		return kara;
	}

	public Instant getUtworzono() {
		return utworzono;
	}

}
