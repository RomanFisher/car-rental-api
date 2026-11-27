package pl.wypozyczalnia.flota.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.wypozyczalnia.flota.model.StatusSamochodu;
import pl.wypozyczalnia.flota.serwis.DaneNowegoSamochodu;
import pl.wypozyczalnia.flota.serwis.DaneSamochoduFloty;
import pl.wypozyczalnia.flota.serwis.SamochodService;

@RestController
@RequestMapping(SamochodController.SCIEZKA)
@Tag(name = "Samochody", description = "Dodawanie, filtrowanie i zmiana statusu samochodow floty.")
public class SamochodController {

	static final String SCIEZKA = "/api/samochody";

	private final SamochodService serwis;

	public SamochodController(SamochodService serwis) {
		this.serwis = serwis;
	}

	@PostMapping
	@Operation(summary = "Dodaj samochod ze statusem DOSTEPNY")
	@ApiResponse(responseCode = "201", description = "Samochod zostal dodany")
	@ApiResponse(responseCode = "400", description = "Niepoprawne dane samochodu",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "Nie znaleziono kategorii",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Numer rejestracyjny jest juz zajety",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public ResponseEntity<DaneSamochoduFloty> dodaj(@Valid @RequestBody DaneNowegoSamochodu dane) {
		DaneSamochoduFloty samochod = serwis.dodaj(dane);
		return ResponseEntity.created(URI.create(SCIEZKA + "/" + samochod.id())).body(samochod);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Pobierz samochod po identyfikatorze")
	@ApiResponse(responseCode = "200", description = "Dane samochodu")
	@ApiResponse(responseCode = "404", description = "Nie znaleziono samochodu",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public DaneSamochoduFloty pobierz(@PathVariable Long id) {
		return serwis.pobierz(id);
	}

	@PatchMapping("/{id}/status")
	@Operation(summary = "Zmien status samochodu",
			description = "Status WYCOFANY nie pozwala na przejscie do innego statusu.")
	@ApiResponse(responseCode = "200", description = "Dane samochodu po zmianie statusu")
	@ApiResponse(responseCode = "400", description = "Brak statusu lub nieznany status",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "Nie znaleziono samochodu",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Samochod zostal wycofany",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public DaneSamochoduFloty zmienStatus(@PathVariable Long id, @Valid @RequestBody ZmianaStatusuSamochodu dane) {
		return serwis.zmienStatus(id, dane.status());
	}

	@GetMapping
	@Operation(summary = "Pobierz samochody z opcjonalnymi filtrami kategorii i statusu")
	@ApiResponse(responseCode = "200", description = "Lista samochodow")
	@ApiResponse(responseCode = "400", description = "Niepoprawny format filtra",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public List<DaneSamochoduFloty> wyszukaj(@RequestParam(required = false) Long kategoriaId,
			@RequestParam(required = false) StatusSamochodu status) {
		return serwis.wyszukaj(kategoriaId, status);
	}
}
