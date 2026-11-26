package pl.wypozyczalnia.klienci.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.wypozyczalnia.klienci.serwis.DaneKlienta;
import pl.wypozyczalnia.klienci.serwis.DaneRejestracjiKlienta;
import pl.wypozyczalnia.klienci.serwis.KlientService;

@RestController
@RequestMapping(KlientController.SCIEZKA_KLIENTOW)
public class KlientController {

	static final String SCIEZKA_KLIENTOW = "/api/klienci";

	private final KlientService serwis;

	public KlientController(KlientService serwis) {
		this.serwis = serwis;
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

}
