package pl.wypozyczalnia.wypozyczenia.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.wypozyczalnia.flota.api.DaneSamochodu;
import pl.wypozyczalnia.wypozyczenia.serwis.DaneRezerwacji;
import pl.wypozyczalnia.wypozyczenia.serwis.DaneWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.serwis.DostepnoscService;
import pl.wypozyczalnia.wypozyczenia.serwis.RezerwacjaService;
import pl.wypozyczalnia.wypozyczenia.serwis.TerminWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.serwis.WypozyczenieService;

@RestController
@RequestMapping(WypozyczenieController.SCIEZKA)
@Tag(name = "Wypozyczenia", description = "Wolne samochody, rezerwacje i lista wypozyczen klienta.")
public class WypozyczenieController {

	static final String SCIEZKA = "/api/wypozyczenia";

	private final RezerwacjaService rezerwacje;
	private final DostepnoscService dostepnosc;
	private final WypozyczenieService wypozyczenia;

	public WypozyczenieController(RezerwacjaService rezerwacje, DostepnoscService dostepnosc,
			WypozyczenieService wypozyczenia) {
		this.rezerwacje = rezerwacje;
		this.dostepnosc = dostepnosc;
		this.wypozyczenia = wypozyczenia;
	}

	@PostMapping
	@Operation(summary = "Zarezerwuj samochod",
			description = "Sprawdza samochod, termin i klienta, a cene liczy wedlug liczby dob.")
	@ApiResponse(responseCode = "201", description = "Rezerwacja zapisana")
	@ApiResponse(responseCode = "400", description = "Niepoprawne dane lub termin",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "Nie znaleziono klienta lub samochodu",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Samochod niedostepny lub zajety w terminie",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "422", description = "Klient nie spelnia warunkow, lista w polu powody",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public ResponseEntity<DaneWypozyczenia> zarezerwuj(@Valid @RequestBody DaneRezerwacji dane) {
		DaneWypozyczenia wypozyczenie = rezerwacje.zarezerwuj(dane);
		return ResponseEntity.created(URI.create(SCIEZKA + "/" + wypozyczenie.id())).body(wypozyczenie);
	}

	@GetMapping
	@Operation(summary = "Pobierz wypozyczenia klienta",
			description = "W kolejnosci zapisu, we wszystkich statusach. Brak wypozyczen daje pusta liste.")
	@ApiResponse(responseCode = "200", description = "Lista wypozyczen")
	@ApiResponse(responseCode = "400", description = "Brak lub niepoprawny identyfikator klienta",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public List<DaneWypozyczenia> pobierzDlaKlienta(
			@Parameter(description = "Identyfikator klienta", example = "1") @RequestParam Long klientId) {
		return wypozyczenia.pobierzDlaKlienta(klientId);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Pobierz wypozyczenie po identyfikatorze",
			description = "Zwraca termin, status, cene planowana, date zwrotu i kare.")
	@ApiResponse(responseCode = "200", description = "Dane wypozyczenia")
	@ApiResponse(responseCode = "404", description = "Nie znaleziono wypozyczenia",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public DaneWypozyczenia pobierz(@PathVariable Long id) {
		return wypozyczenia.pobierz(id);
	}

	@GetMapping("/wolne-samochody")
	@Operation(summary = "Pobierz samochody wolne w terminie",
			description = "Pomija samochody w serwisie, wycofane, zarezerwowane w terminie i niezwrocone.")
	@ApiResponse(responseCode = "200", description = "Lista wolnych samochodow")
	@ApiResponse(responseCode = "400", description = "Brak daty lub niepoprawny termin",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public List<DaneSamochodu> pobierzWolneSamochody(
			@Parameter(description = "Dzien rozpoczecia", example = "2029-05-10")
			@RequestParam("od") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataOd,
			@Parameter(description = "Dzien zwrotu", example = "2029-05-17")
			@RequestParam("do") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataDo) {
		return dostepnosc.pobierzWolneSamochody(new TerminWypozyczenia(dataOd, dataDo));
	}

}
