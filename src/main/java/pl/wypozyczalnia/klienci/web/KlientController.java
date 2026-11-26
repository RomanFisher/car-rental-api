package pl.wypozyczalnia.klienci.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.wypozyczalnia.klienci.api.WeryfikacjaKlientow;
import pl.wypozyczalnia.klienci.api.WynikWeryfikacji;
import pl.wypozyczalnia.klienci.serwis.DaneKlienta;
import pl.wypozyczalnia.klienci.serwis.DaneRejestracjiKlienta;
import pl.wypozyczalnia.klienci.serwis.KlientService;
import pl.wypozyczalnia.wspolne.blad.BrakZasobuException;

@RestController
@RequestMapping(KlientController.SCIEZKA_KLIENTOW)
public class KlientController {

	static final String SCIEZKA_KLIENTOW = "/api/klienci";

	private final KlientService serwis;

	private final WeryfikacjaKlientow weryfikacja;

	public KlientController(KlientService serwis, WeryfikacjaKlientow weryfikacja) {
		this.serwis = serwis;
		this.weryfikacja = weryfikacja;
	}

	@Operation(summary = "Zarejestruj klienta")
	@ApiResponse(responseCode = "201", description = "Klient zarejestrowany")
	@ApiResponse(responseCode = "400", description = "Niepoprawne dane klienta",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Email lub numer prawa jazdy jest juz zarejestrowany",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@PostMapping
	public ResponseEntity<DaneKlienta> zarejestruj(@Valid @RequestBody DaneRejestracjiKlienta dane) {
		DaneKlienta klient = serwis.zarejestruj(dane);
		return ResponseEntity.created(URI.create(SCIEZKA_KLIENTOW + "/" + klient.id())).body(klient);
	}

	@Operation(summary = "Pobierz klienta po identyfikatorze")
	@ApiResponse(responseCode = "200", description = "Dane klienta")
	@ApiResponse(responseCode = "404", description = "Nie znaleziono klienta",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@GetMapping("/{id}")
	public DaneKlienta pobierz(@PathVariable Long id) {
		return serwis.pobierz(id);
	}

	@Operation(summary = "Sprawdz uprawnienia klienta w podanym terminie")
	@ApiResponse(responseCode = "200", description = "Wynik weryfikacji")
	@ApiResponse(responseCode = "400", description = "Niepoprawny termin",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "Nie znaleziono klienta",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@GetMapping("/{id}/uprawnienia")
	public UprawnieniaKlienta sprawdzUprawnienia(@PathVariable Long id,
			@RequestParam("od") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataRozpoczecia,
			@RequestParam("do") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataZwrotu) {
		WynikWeryfikacji wynik = weryfikacja.sprawdz(id, dataRozpoczecia, dataZwrotu);
		if (!wynik.klientIstnieje()) {
			throw new BrakZasobuException("Nie znaleziono klienta o identyfikatorze " + id + ".");
		}
		return new UprawnieniaKlienta(wynik.mozeWynajac(), wynik.powodyOdmowy());
	}

	@Operation(summary = "Ustaw lub zdejmij blokade klienta")
	@ApiResponse(responseCode = "200", description = "Stan blokady zostal ustawiony")
	@ApiResponse(responseCode = "400", description = "Niepoprawne dane blokady",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "Nie znaleziono klienta",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@PatchMapping("/{id}/blokada")
	public DaneKlienta ustawBlokade(@PathVariable Long id, @Valid @RequestBody DaneBlokadyKlienta dane) {
		return serwis.ustawBlokade(id, dane.zablokowany());
	}

	@Operation(summary = "Zmien dane klienta")
	@ApiResponse(responseCode = "200", description = "Dane klienta zostaly zmienione")
	@ApiResponse(responseCode = "400", description = "Niepoprawne dane klienta",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "Nie znaleziono klienta",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Email lub numer prawa jazdy jest juz zarejestrowany",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@PutMapping("/{id}")
	public DaneKlienta edytuj(@PathVariable Long id, @Valid @RequestBody DaneRejestracjiKlienta dane) {
		return serwis.edytuj(id, dane);
	}

	@Operation(summary = "Wyszukaj klientow po nazwisku")
	@ApiResponse(responseCode = "200", description = "Lista klientow")
	@ApiResponse(responseCode = "400", description = "Brak nazwiska",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@GetMapping
	public List<DaneKlienta> wyszukaj(@RequestParam String nazwisko) {
		return serwis.wyszukaj(nazwisko);
	}

}
