package pl.wypozyczalnia.flota.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.wypozyczalnia.flota.serwis.DaneKategorii;
import pl.wypozyczalnia.flota.serwis.DaneNowejKategorii;
import pl.wypozyczalnia.flota.serwis.KategoriaService;

@RestController
@RequestMapping("/api/kategorie")
@Tag(name = "Kategorie", description = "Kategorie samochodow i ich stawki dobowe.")
public class KategoriaController {

	private final KategoriaService serwis;

	public KategoriaController(KategoriaService serwis) {
		this.serwis = serwis;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Dodaj kategorie samochodow",
			description = "Zapisuje kategorie ze stawka dobowa i zwraca jej identyfikator.")
	@ApiResponse(responseCode = "201", description = "Kategoria zostala dodana",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
					schema = @Schema(implementation = DaneKategorii.class)))
	@ApiResponse(responseCode = "400", description = "Niepoprawna nazwa lub stawka dobowa",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Kategoria o tej nazwie juz istnieje",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public DaneKategorii dodaj(@Valid @RequestBody DaneNowejKategorii dane) {
		return serwis.dodaj(dane);
	}

	@GetMapping
	@Operation(summary = "Pobierz wszystkie kategorie samochodow",
			description = "Zwraca kategorie w kolejnosci identyfikatorow. Brak kategorii daje pusta liste.")
	@ApiResponse(responseCode = "200", description = "Lista kategorii",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
					array = @ArraySchema(schema = @Schema(implementation = DaneKategorii.class))))
	public List<DaneKategorii> pobierzWszystkie() {
		return serwis.pobierzWszystkie();
	}
}
